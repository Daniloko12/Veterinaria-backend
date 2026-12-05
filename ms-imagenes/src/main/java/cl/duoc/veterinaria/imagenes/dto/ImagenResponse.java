package cl.duoc.veterinaria.imagenes.dto;

import java.time.Instant;

/**
 * Datos de una imagen (sin los bytes).
 * url: lo que se guarda en el campo "imagen" de productos, categorías o artículos.
 */
public record ImagenResponse(String nombre, String url, String nombreOriginal, String tipo, long tamano, String creadaEn) {

    public static final String PREFIJO_URL = "/api/imagenes/";

    /** Lo usa la consulta JPQL "select new ..." para listar sin cargar los bytes */
    public ImagenResponse(String nombre, String nombreOriginal, String tipo, Long tamano, Instant creadaEn) {
        this(nombre, PREFIJO_URL + nombre, nombreOriginal, tipo, tamano == null ? 0 : tamano,
                creadaEn == null ? "" : creadaEn.toString());
    }
}
