package cl.duoc.veterinaria.carrito.servicio;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import cl.duoc.veterinaria.carrito.dto.ProductoInfo;
import cl.duoc.veterinaria.carrito.excepcion.RecursoNoEncontradoException;
import cl.duoc.veterinaria.carrito.excepcion.ServicioNoDisponibleException;

/**
 * Comunicación entre microservicios: ms-carrito pide a ms-productos el precio, el stock,
 * el nombre y la imagen de cada producto. La dirección se obtiene de Eureka (ver ClienteHttpConfig).
 */
@Component
public class ProductosClient {

    private static final String MENSAJE_CAIDO = "El servicio de productos no está disponible. Intenta más tarde.";

    private final RestClient cliente;

    public ProductosClient(RestClient.Builder builder, @Value("${servicios.productos.url}") String urlProductos) {
        this.cliente = builder.baseUrl(urlProductos).build();
    }

    public ProductoInfo obtener(Long productoId) {
        try {
            ProductoInfo producto = cliente.get().uri("/api/productos/{id}", productoId).retrieve().body(ProductoInfo.class);
            if (producto == null) {
                throw new RecursoNoEncontradoException("No existe el producto " + productoId);
            }
            return producto;
        } catch (HttpClientErrorException.NotFound e) {
            throw new RecursoNoEncontradoException("No existe el producto " + productoId);
        } catch (ResourceAccessException | IllegalStateException | HttpServerErrorException e) {
            throw new ServicioNoDisponibleException(MENSAJE_CAIDO);
        }
    }

    /** Varios productos en una sola llamada: GET /api/productos?ids=1,2,3 */
    public Map<Long, ProductoInfo> obtenerVarios(Collection<Long> ids) {
        if (ids.isEmpty()) {
            return Map.of();
        }
        String lista = ids.stream().map(String::valueOf).collect(Collectors.joining(","));
        try {
            List<ProductoInfo> productos = cliente.get()
                    .uri(uri -> uri.path("/api/productos").queryParam("ids", lista).build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<ProductoInfo>>() { });
            return productos == null ? Map.of()
                    : productos.stream().collect(Collectors.toMap(ProductoInfo::id, Function.identity()));
        } catch (ResourceAccessException | IllegalStateException | HttpServerErrorException e) {
            throw new ServicioNoDisponibleException(MENSAJE_CAIDO);
        }
    }
}
