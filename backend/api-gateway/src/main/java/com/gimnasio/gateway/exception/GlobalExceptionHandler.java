package com.gimnasio.gateway.exception;

import java.util.HashMap;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.gimnasio.gateway.dto.ApiResponse;

// Maneja los errores de seguridad del gateway y los responde con el formato ApiResponse
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Error 401: la petición no trae token.
    @ExceptionHandler(InsufficientAuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> manejarTokenRequerido(InsufficientAuthenticationException ex) {
        ApiResponse<Void> respuestaConError = new ApiResponse<>(
                "TOKEN_REQUERIDO",
                "Debe iniciar sesión para acceder a esta ruta.",
                new HashMap<>());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(respuestaConError);
    }

    // Error 401: el token trae una firma inválida, fue alterado o ya venció.
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> manejarTokenInvalido(AuthenticationException ex) {
        ApiResponse<Void> respuestaConError = new ApiResponse<>(
                "TOKEN_INVALIDO",
                "El token no es válido o ya venció. Inicie sesión de nuevo.",
                new HashMap<>());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(respuestaConError);
    }

    // Error 403: la ruta está bloqueada en el gateway (endpoints /internal/)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> manejarAccesoDenegado(AccessDeniedException ex) {
        ApiResponse<Void> respuestaConError = new ApiResponse<>(
                "ACCESO_DENEGADO",
                "Esta ruta no está disponible desde el gateway.",
                new HashMap<>());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(respuestaConError);
    }
}