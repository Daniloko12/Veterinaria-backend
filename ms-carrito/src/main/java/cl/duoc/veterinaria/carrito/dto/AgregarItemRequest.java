package cl.duoc.veterinaria.carrito.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AgregarItemRequest(
        @Schema(example = "1")
        @NotNull(message = "Indique el producto")
        Long productoId,

        @Schema(example = "1")
        @NotNull(message = "Indique la cantidad")
        @Min(value = 1, message = "La cantidad debe ser al menos 1")
        @Max(value = 99, message = "La cantidad no puede superar 99")
        Integer cantidad) {
}
