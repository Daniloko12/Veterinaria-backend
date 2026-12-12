package cl.duoc.veterinaria.contacto.modelo;

import java.util.Locale;

/** Quién escribió un mensaje: el cliente o el personal de la tienda */
public enum AutorMensaje {
    CLIENTE,
    PERSONAL;

    public String aTexto() {
        return name().toLowerCase(Locale.ROOT);
    }
}
