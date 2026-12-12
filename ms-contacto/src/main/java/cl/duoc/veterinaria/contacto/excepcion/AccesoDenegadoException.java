package cl.duoc.veterinaria.contacto.excepcion;

/** Se transforma en una respuesta 403 (por ejemplo: ver datos de otro cliente) */
public class AccesoDenegadoException extends RuntimeException {

    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
