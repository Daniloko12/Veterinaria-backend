package cl.duoc.veterinaria.blog.dto;

import cl.duoc.veterinaria.blog.modelo.Articulo;

public record ArticuloResponse(Long id, String titulo, String resumen, String contenido, String imagen, String autor,
                               boolean publicado, String fecha, String actualizadoEn) {

    public static ArticuloResponse desde(Articulo articulo) {
        return new ArticuloResponse(articulo.getId(), articulo.getTitulo(), articulo.getResumen(),
                articulo.getContenido(), articulo.getImagen(), articulo.getAutor(), articulo.isPublicado(),
                articulo.getFechaPublicacion().toString(), articulo.getActualizadoEn().toString());
    }
}
