package cl.duoc.veterinaria.carrito.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Nueva cantidad de un producto. 0 lo quita del carrito */
public record CantidadRequest(
        @Schema(example = "2")
        @NotNull(message = "Indique la cantidad")
        @Min(value = 0, message = "La cantidad no puede ser negativa")
        @Max(value = 99, message = "La cantidad no puede superar 99")
        Integer cantidad) {
}
