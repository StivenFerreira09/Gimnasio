package com.gimnasio.autenticacion.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

// Configuración de Spring Security: define qué rutas se pueden usar sin token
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
                        // Rutas públicas
                        .requestMatchers("/login", "/contrasena/**").permitAll()
                        // TEMPORAL: los endpoints internos se protegerán
                        .requestMatchers("/internal/**").permitAll()
                        // Todo lo demás exige estar autenticado
                        .anyRequest().authenticated())
                .build();
    }
}