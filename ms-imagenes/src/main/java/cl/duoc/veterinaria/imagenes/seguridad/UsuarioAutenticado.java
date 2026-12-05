package cl.duoc.veterinaria.imagenes.seguridad;

/** Datos del usuario que vienen dentro del token JWT */
public record UsuarioAutenticado(Long id, String correo, String rol, String nombre) {

    /** Administrador o recepcionista */
    public boolean esPersonal() {
        return "ADMINISTRADOR".equals(rol) || "RECEPCIONISTA".equals(rol);
    }
}
