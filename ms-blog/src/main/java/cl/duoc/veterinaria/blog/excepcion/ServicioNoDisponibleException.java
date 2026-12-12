package cl.duoc.veterinaria.blog.excepcion;

/** Se transforma en una respuesta 503 cuando otro microservicio no responde */
public class ServicioNoDisponibleException extends RuntimeException {

    public ServicioNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}
