package cl.duoc.veterinaria.contacto.dto;

import java.util.List;

import cl.duoc.veterinaria.contacto.modelo.Conversacion;
import cl.duoc.veterinaria.contacto.modelo.Mensaje;

/**
 * Conversación para el frontend.
 * - noLeidos: mensajes sin leer para quien consulta (el cliente o el personal).
 * - mensajes: solo viene al pedir una conversación; en las listas es null.
 */
public record ConversacionResponse(
        Long id,
        String numero,
        String asunto,
        String clienteNombre,
        String clienteCorreo,
        boolean clienteRegistrado,
        String estado,
        int noLeidos,
        String ultimoMensaje,
        String ultimoAutor,
        int cantidadMensajes,
        String creadaEn,
        String actualizadaEn,
        List<MensajeResponse> mensajes) {

    private static final int LARGO_VISTA_PREVIA = 120;

    public static ConversacionResponse resumen(Conversacion conversacion, boolean paraPersonal) {
        return crear(conversacion, paraPersonal, null);
    }

    public static ConversacionResponse detalle(Conversacion conversacion, boolean paraPersonal) {
        return crear(conversacion, paraPersonal,
                conversacion.getMensajes().stream().map(MensajeResponse::desde).toList());
    }

    private static ConversacionResponse crear(Conversacion c, boolean paraPersonal, List<MensajeResponse> mensajes) {
        Mensaje ultimo = c.getUltimoMensaje();
        String vistaPrevia = ultimo == null ? "" : ultimo.getContenido().replaceAll("\\s+", " ").trim();
        if (vistaPrevia.length() > LARGO_VISTA_PREVIA) {
            vistaPrevia = vistaPrevia.substring(0, LARGO_VISTA_PREVIA - 1) + "…";
        }
        return new ConversacionResponse(
                c.getId(),
                String.format("CON-%05d", c.getId()),
                c.getAsunto(),
                c.getClienteNombre(),
                c.getClienteCorreo(),
                c.getUsuarioId() != null,
                c.getEstado().aTexto(),
                paraPersonal ? c.getNoLeidosPersonal() : c.getNoLeidosCliente(),
                vistaPrevia,
                ultimo == null ? "" : ultimo.getAutor().aTexto(),
                c.getMensajes().size(),
                c.getCreadaEn().toString(),
                c.getActualizadaEn().toString(),
                mensajes);
    }
}
