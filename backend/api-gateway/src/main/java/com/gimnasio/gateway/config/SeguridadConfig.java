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
        public SecurityFilterChain filtros(HttpSecurity http, ManejadorErroresSeguridad manejadorErrores)
                        throws Exception {
                return http
                                // CORS: usa la configuración de CorsConfig. Va antes de la validación del
                                // token, porque la consulta previa del navegador (OPTIONS) nunca trae token
                                .cors(Customizer.withDefaults())
                                // CSRF se desactiva: aplica a formularios con sesión, y aquí se usa JWT
                                .csrf(csrf -> csrf.disable())
                                // Sin sesión en el servidor: cada petición se identifica con su token
                                .sessionManagement(
                                                sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                                .authorizeHttpRequests(rutas -> rutas
                                                // Los endpoints internos solo se llaman entre microservicios: nunca se
                                                // publican
                                                .requestMatchers("/api/*/internal/**").denyAll()
                                                // Rutas públicas: el usuario aún no tiene token
                                                .requestMatchers("/api/autenticacion/login",
                                                                "/api/autenticacion/contrasena/**", "/error")
                                                .permitAll()
                                                // Todo lo demás exige un token válido
                                                .anyRequest().authenticated())
                                // Los tokens se validan con el JwtDecoder de JwtConfig.
                                // Si el token es inválido o venció, responde ManejadorErroresSeguridad (401 con
                                // ApiResponse)
                                .oauth2ResourceServer(oauth -> oauth
                                                .jwt(Customizer.withDefaults())
                                                .authenticationEntryPoint(manejadorErrores))
                                // Si falta el token (401) o la ruta está bloqueada (403), también responde
                                // ManejadorErroresSeguridad
                                .exceptionHandling(errores -> errores
                                                .authenticationEntryPoint(manejadorErrores)
                                                .accessDeniedHandler(manejadorErrores))
                                .build();
        }
}