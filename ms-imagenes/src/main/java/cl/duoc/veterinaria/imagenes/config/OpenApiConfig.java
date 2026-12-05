package cl.duoc.veterinaria.imagenes.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;

/** Información que muestra Swagger en http://localhost:8086/swagger-ui.html */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI documentacion() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Imágenes - Veterinaria San Marcos")
                        .version("1.0")
                        .description("Fotos de productos, categorías y artículos. Ver una imagen es público; subir y eliminar requiere un token de administrador. Para cambiar la foto de un producto: 1) sube la foto con POST /api/imagenes, 2) copia la url de la respuesta y 3) úsala en el campo imagen de PUT /api/productos/{id}."))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")));
    }
}
