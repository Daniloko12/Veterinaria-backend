package cl.duoc.veterinaria.contacto;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

/**
 * Microservicio de contacto (puerto 8084).
 * Guarda las conversaciones entre los clientes y el personal de la tienda:
 * el cliente escribe desde la página Contacto, el administrador o el recepcionista
 * le responde desde el panel y el cliente ve la respuesta en "Mis mensajes".
 */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class MsContactoApplication {

    public static void main(String[] args) {
        SpringApplication.run(MsContactoApplication.class, args);
    }
}
