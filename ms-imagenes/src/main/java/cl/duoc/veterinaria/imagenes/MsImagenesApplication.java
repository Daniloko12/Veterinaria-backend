package cl.duoc.veterinaria.imagenes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

/**
 * Microservicio de imágenes (puerto 8086).
 * Guarda las fotos en su propia base de datos y las entrega por el gateway
 * (GET /api/imagenes/{nombre}). Los demás microservicios solo guardan la URL.
 */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class MsImagenesApplication {

    public static void main(String[] args) {
        SpringApplication.run(MsImagenesApplication.class, args);
    }
}
