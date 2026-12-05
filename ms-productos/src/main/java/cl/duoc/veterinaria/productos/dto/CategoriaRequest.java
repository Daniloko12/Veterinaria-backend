package cl.duoc.veterinaria.productos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequest(
        @Schema(example = "Snacks")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50, message = "El nombre no puede superar 50 caracteres")
        String nombre,

        @Schema(example = "Premios y golosinas para perros y gatos.")
        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 200, message = "La descripción no puede superar 200 caracteres")
        String descripcion,

        @Schema(example = "/api/imagenes/ali-001-alimento-perro.webp", description = "URL que entrega POST /api/imagenes (ms-imagenes)")
        @NotBlank(message = "Seleccione una imagen")
        @Size(max = 500, message = "La URL de la imagen no puede superar 500 caracteres")
        String imagen) {
}
