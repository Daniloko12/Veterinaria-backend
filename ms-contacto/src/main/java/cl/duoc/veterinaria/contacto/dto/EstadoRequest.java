package cl.duoc.veterinaria.contacto.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/** "cerrada" para dar el caso por resuelto, "abierta" para reabrirlo */
public record EstadoRequest(
        @Schema(example = "cerrada", allowableValues = {"cerrada", "abierta"})
        @NotBlank(message = "Indique el nuevo estado")
        String estado) {
}
