package cl.duoc.veterinaria.contacto.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;

/** Información que muestra Swagger en http://localhost:8084/swagger-ui.html */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI documentacion() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Contacto - Veterinaria San Marcos")
                        .version("1.0")
                        .description("Conversaciones entre clientes y el personal. Cualquiera puede escribir desde Contacto; para ver y responder conversaciones se necesita un token (obtenlo en ms-usuarios con POST /api/auth/login y pégalo en Authorize)."))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")));
    }
}
