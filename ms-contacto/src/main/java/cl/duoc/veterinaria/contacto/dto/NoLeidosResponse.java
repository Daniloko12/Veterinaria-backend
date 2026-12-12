package cl.duoc.veterinaria.contacto.dto;

/**
 * Avisos para el menú.
 * - Cliente: noLeidos = respuestas del personal que todavía no lee.
 * - Personal: noLeidos = conversaciones con mensajes nuevos; pendientes = esperando respuesta.
 */
public record NoLeidosResponse(long noLeidos, long pendientes) {
}
