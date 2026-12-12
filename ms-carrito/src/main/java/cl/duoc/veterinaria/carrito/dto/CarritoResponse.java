package cl.duoc.veterinaria.carrito.dto;

import java.util.List;

/**
 * Carrito para el frontend.
 * - preciosActualizados: false si ms-productos no respondió y se muestran los últimos precios guardados.
 * - avisos: cambios que el cliente debe saber (precio distinto, poco stock, producto que ya no existe).
 */
public record CarritoResponse(List<Item> items, int total, int cantidadTotal, boolean preciosActualizados,
                              List<String> avisos) {

    /**
     * Un producto del carrito. precio = unitario final (con descuento); disponible = hay stock para la cantidad.
     */
    public record Item(Long productoId, String nombre, int precio, int precioNormal, int descuento, int cantidad,
                       int stock, String imagen, int subtotal, boolean disponible) {
    }
}
