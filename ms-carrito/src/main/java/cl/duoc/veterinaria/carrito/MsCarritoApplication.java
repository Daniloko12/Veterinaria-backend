package cl.duoc.veterinaria.carrito;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

/**
 * Microservicio de carrito (puerto 8087).
 * Guarda el carrito de cada usuario conectado, así lo recupera desde cualquier
 * computador. Los precios y el stock se piden en el momento a ms-productos.
 */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class MsCarritoApplication {

    public static void main(String[] args) {
        SpringApplication.run(MsCarritoApplication.class, args);
    }
}
