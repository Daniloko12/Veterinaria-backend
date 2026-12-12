package cl.duoc.veterinaria.carrito.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Lo que el carrito necesita de un producto (respuesta de ms-productos) */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductoInfo(Long id, String nombre, int precio, int descuento, int precioFinal, int stock, String imagen) {
}
