package com.gimnasio.autenticacion.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

// Configuración de Spring Security
// @EnableMethodSecurity: permite usar @PreAuthorize en los controladores para exigir permisos
@Configuration
@EnableMethodSecurity
public class SeguridadConfig {

    @Bean
    public SecurityFilterChain filtros(HttpSecurity http, JwtAuthenticationConverter convertidor,
            ManejadorErroresSeguridad manejadorErrores) throws Exception {
        return http
                // CSRF se desactiva: aplica a formularios con sesión, y aquí se usa JWT
                .csrf(csrf -> csrf.disable())
                // Sin sesión en el servidor: cada petición se identifica con su token
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(rutas -> rutas
                        // Rutas públicas: el usuario aún no tiene token
                        // Las de Swagger son para ver y probar la documentación de la API
                        .requestMatchers("/login", "/contrasena/**", "/error",
                                "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**")
                        .permitAll()
                        // Todo lo demás exige un token válido, incluido /internal/**
                        .anyRequest().authenticated())
                // Los tokens se validan con el JwtDecoder de JwtConfig.
                // Si el token es inválido o venció, responde ManejadorErroresSeguridad (401 con
                // ApiResponse)
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(convertidor))
                        .authenticationEntryPoint(manejadorErrores))
                // Si falta el token (401), también responde ManejadorErroresSeguridad
                .exceptionHandling(errores -> errores
                        .authenticationEntryPoint(manejadorErrores)
                        .accessDeniedHandler(manejadorErrores))
                .build();
    }

    // Le dice a Spring que los permisos del usuario están en el claim "permisos"
    // del token,
    // sin agregarles ningún prefijo. Así
    // @PreAuthorize("hasAuthority('ROL_PERMISO_ADMINISTRAR')")
    // compara directamente con los nombres de la tabla permiso
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter permisos = new JwtGrantedAuthoritiesConverter();
        permisos.setAuthoritiesClaimName("permisos");
        permisos.setAuthorityPrefix("");

        JwtAuthenticationConverter convertidor = new JwtAuthenticationConverter();
        convertidor.setJwtGrantedAuthoritiesConverter(permisos);
        return convertidor;
    }
}