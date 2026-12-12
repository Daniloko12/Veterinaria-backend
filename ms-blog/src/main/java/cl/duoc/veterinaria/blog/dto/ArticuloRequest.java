package cl.duoc.veterinaria.blog.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ArticuloRequest(
        @Schema(example = "Cómo cepillar los dientes de tu perro")
        @NotBlank(message = "El título es obligatorio")
        @Size(max = 150, message = "El título no puede superar 150 caracteres")
        String titulo,

        @Schema(example = "Una rutina simple para prevenir el sarro y el mal aliento.")
        @NotBlank(message = "El resumen es obligatorio")
        @Size(max = 300, message = "El resumen no puede superar 300 caracteres")
        String resumen,

        @Schema(example = "Primer párrafo.\n\nSegundo párrafo.", description = "Los párrafos se separan con una línea en blanco")
        @NotBlank(message = "El contenido es obligatorio")
        @Size(max = 10000, message = "El contenido no puede superar 10000 caracteres")
        String contenido,

        @Schema(example = "/api/imagenes/ali-003-snack-dental.webp", description = "URL que entrega POST /api/imagenes (ms-imagenes)")
        @NotBlank(message = "Seleccione una imagen")
        @Size(max = 500, message = "La URL de la imagen no puede superar 500 caracteres")
        String imagen,

        @Schema(example = "Equipo Veterinaria San Marcos")
        @Size(max = 100, message = "El autor no puede superar 100 caracteres")
        String autor,

        @Schema(example = "true", description = "false = borrador (solo lo ve el administrador)")
        @NotNull(message = "Indique si el artículo está publicado")
        Boolean publicado) {
}
