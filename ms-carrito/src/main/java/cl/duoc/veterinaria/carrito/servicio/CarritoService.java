package cl.duoc.veterinaria.carrito.servicio;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.duoc.veterinaria.carrito.dto.AgregarItemRequest;
import cl.duoc.veterinaria.carrito.dto.CarritoResponse;
import cl.duoc.veterinaria.carrito.dto.ProductoInfo;
import cl.duoc.veterinaria.carrito.excepcion.ConflictoException;
import cl.duoc.veterinaria.carrito.excepcion.RecursoNoEncontradoException;
import cl.duoc.veterinaria.carrito.excepcion.ServicioNoDisponibleException;
import cl.duoc.veterinaria.carrito.modelo.ItemCarrito;
import cl.duoc.veterinaria.carrito.repositorio.ItemCarritoRepository;

/**
 * Reglas del carrito:
 * - Cada usuario conectado tiene su carrito guardado en la base (lo ve desde cualquier computador).
 * - Al mostrarlo, los precios y el stock se piden en ese momento a ms-productos.
 * - No se puede pedir más que el stock disponible.
 * - Si un producto ya no existe, se quita del carrito y se avisa.
 * - Si ms-productos no responde, se muestra con los últimos precios guardados y se avisa.
 */
@Service
public class CarritoService {

    private final ItemCarritoRepository items;
    private final ProductosClient productos;

    public CarritoService(ItemCarritoRepository items, ProductosClient productos) {
        this.items = items;
        this.productos = productos;
    }

    @Transactional
    public CarritoResponse obtener(Long usuarioId) {
        return armarCarrito(usuarioId, new ArrayList<>());
    }

    /** Suma la cantidad si el producto ya estaba en el carrito */
    @Transactional
    public CarritoResponse agregar(Long usuarioId, Long productoId, int cantidad) {
        ProductoInfo producto = productos.obtener(productoId);
        ItemCarrito item = items.findByUsuarioIdAndProductoId(usuarioId, productoId)
                .orElseGet(() -> new ItemCarrito(usuarioId, productoId, 0));
        int nuevaCantidad = item.getCantidad() + cantidad;
        revisarStock(producto, nuevaCantidad);
        item.setCantidad(nuevaCantidad);
        item.copiarDatos(producto.nombre(), producto.precioFinal(), producto.imagen());
        items.save(item);
        return armarCarrito(usuarioId, new ArrayList<>());
    }

    /** Cambia la cantidad; 0 quita el producto */
    @Transactional
    public CarritoResponse cambiarCantidad(Long usuarioId, Long productoId, int cantidad) {
        ItemCarrito item = items.findByUsuarioIdAndProductoId(usuarioId, productoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("El producto " + productoId + " no está en el carrito"));
        if (cantidad <= 0) {
            items.delete(item);
        } else {
            ProductoInfo producto = productos.obtener(productoId);
            revisarStock(producto, cantidad);
            item.setCantidad(cantidad);
            item.copiarDatos(producto.nombre(), producto.precioFinal(), producto.imagen());
            items.save(item);
        }
        return armarCarrito(usuarioId, new ArrayList<>());
    }

    @Transactional
    public CarritoResponse quitar(Long usuarioId, Long productoId) {
        items.findByUsuarioIdAndProductoId(usuarioId, productoId).ifPresent(items::delete);
        return armarCarrito(usuarioId, new ArrayList<>());
    }

    @Transactional
    public void vaciar(Long usuarioId) {
        items.deleteByUsuarioId(usuarioId);
    }

    /**
     * Junta el carrito que el usuario armó sin sesión (en su navegador) con el guardado en la base.
     * Si la suma supera el stock, queda en el máximo disponible y se avisa.
     */
    @Transactional
    public CarritoResponse fusionar(Long usuarioId, List<AgregarItemRequest> nuevos) {
        List<String> avisos = new ArrayList<>();
        List<Long> ids = nuevos.stream().map(AgregarItemRequest::productoId).distinct().toList();
        Map<Long, ProductoInfo> datos = productos.obtenerVarios(ids);
        for (AgregarItemRequest nuevo : nuevos) {
            ProductoInfo producto = datos.get(nuevo.productoId());
            if (producto == null || producto.stock() <= 0) {
                continue;
            }
            ItemCarrito item = items.findByUsuarioIdAndProductoId(usuarioId, nuevo.productoId())
                    .orElseGet(() -> new ItemCarrito(usuarioId, nuevo.productoId(), 0));
            int cantidad = item.getCantidad() + nuevo.cantidad();
            if (cantidad > producto.stock()) {
                cantidad = producto.stock();
                avisos.add("De \"" + producto.nombre() + "\" solo hay " + producto.stock() + " unidades");
            }
            item.setCantidad(cantidad);
            item.copiarDatos(producto.nombre(), producto.precioFinal(), producto.imagen());
            items.save(item);
        }
        return armarCarrito(usuarioId, avisos);
    }

    private CarritoResponse armarCarrito(Long usuarioId, List<String> avisos) {
        List<ItemCarrito> guardados = items.findByUsuarioIdOrderByAgregadoEnAscIdAsc(usuarioId);
        Map<Long, ProductoInfo> actuales;
        boolean actualizados = true;
        try {
            actuales = productos.obtenerVarios(guardados.stream().map(ItemCarrito::getProductoId).toList());
        } catch (ServicioNoDisponibleException e) {
            actuales = Map.of();
            actualizados = false;
            if (!guardados.isEmpty()) {
                avisos.add("No pudimos confirmar los precios porque el catálogo no responde. Se muestran los últimos guardados.");
            }
        }

        List<CarritoResponse.Item> respuesta = new ArrayList<>();
        int total = 0;
        int unidades = 0;
        for (ItemCarrito item : guardados) {
            ProductoInfo producto = actuales.get(item.getProductoId());
            if (actualizados && producto == null) {
                avisos.add("\"" + item.getNombre() + "\" ya no está disponible y se quitó del carrito");
                items.delete(item);
                continue;
            }
            if (producto != null) {
                if (item.getPrecio() != null && item.getPrecio() != producto.precioFinal()) {
                    avisos.add("El precio de \"" + producto.nombre() + "\" cambió a $" + producto.precioFinal());
                }
                item.copiarDatos(producto.nombre(), producto.precioFinal(), producto.imagen());
            }
            int precio = item.getPrecio();
            int stock = producto == null ? item.getCantidad() : producto.stock();
            boolean disponible = stock >= item.getCantidad();
            if (producto != null && !disponible) {
                avisos.add(stock == 0
                        ? "\"" + producto.nombre() + "\" se agotó"
                        : "De \"" + producto.nombre() + "\" solo quedan " + stock + " unidades");
            }
            int subtotal = precio * item.getCantidad();
            total += subtotal;
            unidades += item.getCantidad();
            respuesta.add(new CarritoResponse.Item(item.getProductoId(), item.getNombre(), precio,
                    producto == null ? precio : producto.precio(), producto == null ? 0 : producto.descuento(),
                    item.getCantidad(), stock, item.getImagen(), subtotal, disponible));
        }
        return new CarritoResponse(respuesta, total, unidades, actualizados, avisos);
    }

    private static void revisarStock(ProductoInfo producto, int cantidad) {
        if (producto.stock() <= 0) {
            throw new ConflictoException("cantidad", "\"" + producto.nombre() + "\" está agotado");
        }
        if (cantidad > producto.stock()) {
            throw new ConflictoException("cantidad",
                    "Solo hay " + producto.stock() + " unidades de \"" + producto.nombre() + "\"");
        }
    }
}
