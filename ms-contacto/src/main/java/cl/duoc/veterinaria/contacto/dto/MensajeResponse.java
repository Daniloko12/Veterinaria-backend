package cl.duoc.veterinaria.contacto.dto;

import cl.duoc.veterinaria.contacto.modelo.Mensaje;

/** Un mensaje de la conversación. autor = "cliente" o "personal" */
public record MensajeResponse(Long id, String autor, String autorNombre, String contenido, String enviadoEn) {

    public static MensajeResponse desde(Mensaje mensaje) {
        return new MensajeResponse(mensaje.getId(), mensaje.getAutor().aTexto(), mensaje.getAutorNombre(),
                mensaje.getContenido(), mensaje.getEnviadoEn().toString());
    }
}
