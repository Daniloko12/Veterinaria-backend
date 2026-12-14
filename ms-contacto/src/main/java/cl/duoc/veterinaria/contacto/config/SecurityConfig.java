package cl.duoc.veterinaria.contacto.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.fasterxml.jackson.databind.ObjectMapper;

import cl.duoc.veterinaria.contacto.seguridad.JwtAuthFilter;
import cl.duoc.veterinaria.contacto.seguridad.JwtService;
import cl.duoc.veterinaria.contacto.seguridad.RespuestasSeguridad;

/**
 * Reglas de acceso del contacto:
 * - Cualquiera (incluso sin cuenta) puede escribir desde la página Contacto.
 * - Ver la bandeja completa: ADMINISTRADOR y RECEPCIONISTA.
 * - Cerrar (dar por resuelta) o reabrir una conversación: ADMINISTRADOR y RECEPCIONISTA.
 * - Eliminar una conversación: solo ADMINISTRADOR.
 * - Lo demás requiere sesión; el servicio revisa que el cliente solo vea sus conversaciones.
 */
@Configuration
public class SecurityConfig {

    private static final String ADMIN = "ADMINISTRADOR";
    private static final String RECEPCION = "RECEPCIONISTA";

    @Bean
    public SecurityFilterChain filtros(HttpSecurity http, JwtService jwtService, ObjectMapper mapper) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
            .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(reglas -> reglas
                .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/error").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/contacto/conversaciones").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/contacto/conversaciones").hasAnyRole(ADMIN, RECEPCION)
                .requestMatchers(HttpMethod.PATCH, "/api/contacto/conversaciones/*/estado").hasAnyRole(ADMIN, RECEPCION)
                .requestMatchers(HttpMethod.DELETE, "/api/contacto/conversaciones/*").hasRole(ADMIN)
                .anyRequest().authenticated())
            .exceptionHandling(errores -> errores
                .authenticationEntryPoint(RespuestasSeguridad.sinAutenticacion(mapper))
                .accessDeniedHandler(RespuestasSeguridad.sinPermiso(mapper)))
            .addFilterBefore(new JwtAuthFilter(jwtService), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(@Value("${app.cors.origenes}") List<String> origenes) {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(origenes);
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/**", cors);
        return fuente;
    }
}
