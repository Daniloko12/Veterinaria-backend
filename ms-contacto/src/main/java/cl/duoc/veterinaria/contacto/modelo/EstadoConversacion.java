package cl.duoc.veterinaria.contacto.modelo;

import java.util.Locale;

/**
 * Estados de una conversación:
 * - PENDIENTE: el cliente escribió y espera respuesta del personal.
 * - RESPONDIDA: el personal respondió y ahora le toca al cliente.
 * - CERRADA: el caso se dio por resuelto (si alguien vuelve a escribir, se reabre).
 */
public enum EstadoConversacion {
    PENDIENTE,
    RESPONDIDA,
    CERRADA;

    /** Texto que usa el frontend: "pendiente", "respondida" o "cerrada" */
    public String aTexto() {
        return name().toLowerCase(Locale.ROOT);
    }
}
