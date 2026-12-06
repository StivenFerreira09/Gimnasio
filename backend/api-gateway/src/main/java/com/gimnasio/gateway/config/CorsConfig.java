package com.gimnasio.gateway.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

// CORS: le dice al navegador qué páginas (orígenes) pueden llamar al gateway.
// El frontend con Vite corre en http://localhost:5173 y el gateway en el 8080; sin esto,
// el navegador bloquea las peticiones del frontend aunque el backend funcione.
@Configuration
public class CorsConfig {

    // Spring Security usa este bean cuando en SeguridadConfig se activa .cors(...)
    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${cors.origenes-permitidos}") String origenesPermitidos) {

        CorsConfiguration configuracion = new CorsConfiguration();

        // Orígenes permitidos: vienen de application.properties (se pueden poner varios separados por coma)
        configuracion.setAllowedOrigins(List.of(origenesPermitidos.split(",")));

        // Métodos HTTP que usa la API. OPTIONS es la consulta previa que hace el navegador
        configuracion.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

        // Encabezados que puede enviar el frontend: el token y el tipo de contenido (JSON)
        configuracion.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        // El navegador guarda la respuesta de la consulta previa por 1 hora y no la repite en cada petición
        configuracion.setMaxAge(3600L);

        // Se aplica a todas las rutas de la API
        UrlBasedCorsConfigurationSource fuente = new UrlBasedCorsConfigurationSource();
        fuente.registerCorsConfiguration("/api/**", configuracion);
        return fuente;
    }
}