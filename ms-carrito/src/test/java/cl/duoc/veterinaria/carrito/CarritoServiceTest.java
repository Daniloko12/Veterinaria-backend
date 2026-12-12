package cl.duoc.veterinaria.carrito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import cl.duoc.veterinaria.carrito.dto.CarritoResponse;
import cl.duoc.veterinaria.carrito.dto.ProductoInfo;
import cl.duoc.veterinaria.carrito.excepcion.ConflictoException;
import cl.duoc.veterinaria.carrito.excepcion.ServicioNoDisponibleException;
import cl.duoc.veterinaria.carrito.modelo.ItemCarrito;
import cl.duoc.veterinaria.carrito.repositorio.ItemCarritoRepository;
import cl.duoc.veterinaria.carrito.servicio.CarritoService;
import cl.duoc.veterinaria.carrito.servicio.ProductosClient;

/**
 * Pruebas del carrito. La base de datos y ms-productos se reemplazan por mocks de Mockito.
 */
class CarritoServiceTest {

    private static final ProductoInfo SNACK = new ProductoInfo(10L, "Snack dental para perros", 4590, 25, 3443, 18,
            "/api/imagenes/ali-003-snack-dental.webp");

    private final ItemCarritoRepository items = mock(ItemCarritoRepository.class);
    private final ProductosClient productos = mock(ProductosClient.class);
    private final CarritoService servicio = new CarritoService(items, productos);

    private ItemCarrito guardado(int cantidad, int precio) {
        ItemCarrito item = new ItemCarrito(3L, 10L, cantidad);
        item.copiarDatos("Snack dental para perros", precio, "/api/imagenes/ali-003-snack-dental.webp");
        return item;
    }

    @Test
    void noSePuedeAgregarMasQueElStockDisponible() {
        when(productos.obtener(10L)).thenReturn(SNACK);
        when(items.findByUsuarioIdAndProductoId(3L, 10L)).thenReturn(Optional.of(guardado(15, 3443)));

        assertThrows(ConflictoException.class, () -> servicio.agregar(3L, 10L, 5));
    }

    @Test
    void elTotalUsaElPrecioActualDeMsProductos() {
        when(items.findByUsuarioIdOrderByAgregadoEnAscIdAsc(3L)).thenReturn(List.of(guardado(2, 3443)));
        when(productos.obtenerVarios(anyList())).thenReturn(Map.of(10L, SNACK));

        CarritoResponse carrito = servicio.obtener(3L);

        assertEquals(6886, carrito.total());
        assertEquals(2, carrito.cantidadTotal());
        assertTrue(carrito.preciosActualizados());
        assertTrue(carrito.avisos().isEmpty());
    }

    @Test
    void siCambioElPrecioSeAvisa() {
        when(items.findByUsuarioIdOrderByAgregadoEnAscIdAsc(3L)).thenReturn(List.of(guardado(1, 4590)));
        when(productos.obtenerVarios(anyList())).thenReturn(Map.of(10L, SNACK));

        CarritoResponse carrito = servicio.obtener(3L);

        assertEquals(3443, carrito.total());
        assertEquals(1, carrito.avisos().size());
    }

    @Test
    void siMsProductosNoRespondeSeMuestranLosUltimosPreciosGuardados() {
        when(items.findByUsuarioIdOrderByAgregadoEnAscIdAsc(3L)).thenReturn(List.of(guardado(2, 3443)));
        when(productos.obtenerVarios(anyList())).thenThrow(new ServicioNoDisponibleException("caído"));

        CarritoResponse carrito = servicio.obtener(3L);

        assertEquals(6886, carrito.total());
        assertFalse(carrito.preciosActualizados());
        assertEquals(1, carrito.avisos().size());
    }

    @Test
    void unProductoQueYaNoExisteSeQuitaDelCarrito() {
        ItemCarrito item = guardado(1, 3443);
        when(items.findByUsuarioIdOrderByAgregadoEnAscIdAsc(3L)).thenReturn(List.of(item));
        when(productos.obtenerVarios(anyList())).thenReturn(Map.of());

        CarritoResponse carrito = servicio.obtener(3L);

        assertTrue(carrito.items().isEmpty());
        verify(items).delete(item);
    }
}
