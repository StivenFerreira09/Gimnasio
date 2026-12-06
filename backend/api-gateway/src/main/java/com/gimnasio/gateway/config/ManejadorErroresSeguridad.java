package com.gimnasio.gateway.config;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Los errores de seguridad (falta el token, token inválido, ruta bloqueada) ocurren en los filtros,
// antes de llegar a un controlador, así que el GlobalExceptionHandler no los ve por sí solo.
// Esta clase los atrapa y se los pasa al GlobalExceptionHandler para que responda con ApiResponse.
@Component
public class ManejadorErroresSeguridad implements AuthenticationEntryPoint, AccessDeniedHandler {

    // Componente de Spring que busca el @ExceptionHandler que corresponde a cada
    // error
    private final HandlerExceptionResolver resolver;

    // @Qualifier: hay varios HandlerExceptionResolver; se pide el que usa los
    // @ExceptionHandler
    public ManejadorErroresSeguridad(@Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver) {
        this.resolver = resolver;
    }

    // Se ejecuta cuando la petición no trae token o el token no es válido (401)
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
            AuthenticationException ex) throws IOException {
        resolver.resolveException(request, response, null, ex);
    }

    // Se ejecuta cuando el token es válido pero la ruta está bloqueada (403)
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
            AccessDeniedException ex) throws IOException {
        resolver.resolveException(request, response, null, ex);
    }
}