package cl.duoc.veterinaria.contacto.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Lo que envía el formulario de la página Contacto */
public record NuevaConversacionRequest(
        @Schema(example = "Pedro Soto")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
        String nombre,

        @Schema(example = "cliente@correo.cl", description = "Si hay sesión iniciada se usa el correo de la cuenta")
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "Ingrese un correo válido")
        @Size(max = 100, message = "El correo no puede superar 100 caracteres")
        String correo,

        @Schema(example = "Consulta por un pedido")
        @NotBlank(message = "El asunto es obligatorio")
        @Size(max = 120, message = "El asunto no puede superar 120 caracteres")
        String asunto,

        @Schema(example = "Hola, quería saber cuándo llega mi pedido ORD-00004.")
        @NotBlank(message = "El mensaje es obligatorio")
        @Size(max = 2000, message = "El mensaje no puede superar 2000 caracteres")
        String mensaje) {
}
