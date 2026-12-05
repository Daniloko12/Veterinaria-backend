package cl.duoc.veterinaria.productos.servicio;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import cl.duoc.veterinaria.productos.excepcion.ServicioNoDisponibleException;
import cl.duoc.veterinaria.productos.excepcion.SolicitudInvalidaException;

/**
 * Comunicación con ms-imagenes: antes de guardar un producto o una categoría se revisa
 * que su imagen exista de verdad. Así la tienda nunca muestra una imagen rota.
 * La dirección de ms-imagenes se obtiene de Eureka (ver ClienteHttpConfig).
 */
@Component
public class ImagenesClient {

    /** Las imágenes se suben con POST /api/imagenes y se usan con esta URL */
    public static final String PREFIJO = "/api/imagenes/";

    private final RestClient cliente;

    public ImagenesClient(RestClient.Builder builder, @Value("${servicios.imagenes.url}") String urlImagenes) {
        this.cliente = builder.baseUrl(urlImagenes).build();
    }

    /**
     * Devuelve la URL normalizada (/api/imagenes/nombre) si la imagen existe.
     * Acepta también la URL completa (http://localhost:8080/api/imagenes/nombre).
     */
    public String validar(String campo, String url) {
        String ruta = url == null ? "" : url.trim();
        int inicio = ruta.indexOf(PREFIJO);
        String nombre = inicio < 0 ? "" : ruta.substring(inicio + PREFIJO.length());
        if (nombre.isBlank() || nombre.contains("/") || nombre.contains("?")) {
            throw new SolicitudInvalidaException(campo,
                    "La imagen debe subirse primero con POST /api/imagenes; usa la URL que entrega (/api/imagenes/...)");
        }
        try {
            cliente.get().uri("/api/imagenes/{nombre}/info", nombre).retrieve().toBodilessEntity();
            return PREFIJO + nombre;
        } catch (HttpClientErrorException.NotFound e) {
            throw new SolicitudInvalidaException(campo, "La imagen \"" + nombre + "\" no existe. Súbela con POST /api/imagenes");
        } catch (ResourceAccessException | IllegalStateException | HttpServerErrorException e) {
            // ResourceAccessException: no responde. IllegalStateException: no está registrado en Eureka.
            // HttpServerErrorException: respondió con error (por ejemplo, su base de datos está caída).
            throw new ServicioNoDisponibleException(
                    "No se pudo revisar la imagen porque el servicio de imágenes no está disponible. Intenta más tarde.");
        }
    }
}
