package cl.duoc.veterinaria.contacto.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Respuesta dentro de una conversación (del cliente o del personal) */
public record MensajeRequest(
        @Schema(example = "¡Hola! Tu pedido sale hoy y llega en 2 días hábiles.")
        @NotBlank(message = "Escribe un mensaje")
        @Size(max = 2000, message = "El mensaje no puede superar 2000 caracteres")
        String contenido) {
}
