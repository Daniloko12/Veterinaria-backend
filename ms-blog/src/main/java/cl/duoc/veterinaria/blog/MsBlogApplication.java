package cl.duoc.veterinaria.blog;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

/**
 * Microservicio de blog (puerto 8085).
 * Guarda los artículos del blog. Cualquiera puede leerlos; el administrador
 * los crea, edita, publica u oculta desde el panel.
 */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class MsBlogApplication {

    public static void main(String[] args) {
        SpringApplication.run(MsBlogApplication.class, args);
    }
}
