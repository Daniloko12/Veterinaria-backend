package cl.duoc.veterinaria.productos.excepcion;

/** Se transforma en una respuesta 503 cuando otro microservicio (ms-imagenes) no responde */
public class ServicioNoDisponibleException extends RuntimeException {

    public ServicioNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}
