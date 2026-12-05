package com.gimnasio.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

// Seguridad del gateway
// valida el token antes de reenviar la petición. Los permisos los revisa cada microservicio.
@Configuration
public class SeguridadConfig {

    @Bean
    public SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        return http
                // CSRF se desactiva: aplica a formularios con sesión, y aquí se usa JWT
                .csrf(csrf -> csrf.disable())
                // Sin sesión en el servidor: cada petición se identifica con su token
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(rutas -> rutas
                        // Los endpoints internos solo se llaman entre microservicios: nunca se publican
                        .requestMatchers("/api/*/internal/**").denyAll()
                        // Rutas públicas: el usuario aún no tiene token
                        .requestMatchers("/api/autenticacion/login", "/api/autenticacion/contrasena/**", "/error")
                        .permitAll()
                        // Todo lo demás exige un token válido
                        .anyRequest().authenticated())
                // Los tokens se validan con el JwtDecoder de JwtConfig
                .oauth2ResourceServer(oauth -> oauth.jwt(Customizer.withDefaults()))
                .build();
    }
}