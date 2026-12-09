package com.gimnasio.ms_membresias.exception;

import java.util.*;
import com.gimnasio.ms_membresias.dto.ApiResponse;
import org.springframework.http.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.ConversionNotSupportedException;
import org.springframework.beans.TypeMismatchException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;

@RestControllerAdvice
public class ManejadorErrores {
    private static final Logger log = LoggerFactory.getLogger(ManejadorErrores.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    ResponseEntity<ApiResponse<Void>> noExiste(ResourceNotFoundException e) {
        return ResponseEntity.status(404).body(new ApiResponse<>("HTTP_404", e.getMessage(), Map.of()));
    }

    @ExceptionHandler(ReglaNegocioException.class)
    ResponseEntity<ApiResponse<Void>> reglaNegocio(ReglaNegocioException e) {
        return ResponseEntity.status(409).body(new ApiResponse<>("HTTP_409", e.getMessage(), Map.of()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<ApiResponse<Void>> accesoDenegado() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ApiResponse<>("HTTP_403", "No tiene permiso para esta operacion", Map.of()));
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<ApiResponse<Void>> regla(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(new ApiResponse<>("HTTP_" + e.getStatusCode().value(),
                Objects.requireNonNullElse(e.getReason(), "Error en la solicitud"), Map.of()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiResponse<Void>> validacion(MethodArgumentNotValidException e) {
        Map<String, String> campos = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(f -> campos.putIfAbsent(f.getField(),
                Objects.requireNonNullElse(f.getDefaultMessage(), "Dato invalido")));
        return ResponseEntity.badRequest()
                .body(new ApiResponse<>("DATOS_INVALIDOS", "Revise los datos enviados", campos));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ApiResponse<Void>> json() {
        return ResponseEntity.badRequest().body(new ApiResponse<>("JSON_INVALIDO", "JSON o valor no valido", Map.of()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ApiResponse<Void>> integridad() {
        return ResponseEntity.status(409).body(
                new ApiResponse<>("CONFLICTO_INTEGRIDAD", "Conflicto de integridad en la base de datos", Map.of()));
    }

    @ExceptionHandler(DataAccessException.class)
    ResponseEntity<ApiResponse<Void>> datos() {
        return ResponseEntity.status(503)
                .body(new ApiResponse<>("BASE_DATOS_NO_DISPONIBLE", "No se pudo consultar la base de datos", Map.of()));
    }

    // Error 401: la petición no trae token (llega desde ManejadorErroresSeguridad)
    @ExceptionHandler(InsufficientAuthenticationException.class)
    ResponseEntity<ApiResponse<Void>> tokenRequerido() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ApiResponse<>("TOKEN_REQUERIDO", "Debe iniciar sesión para acceder a esta ruta.", Map.of()));
    }

    // Error 401: el token tiene una firma inválida, fue alterado o ya venció
    // (el método de arriba es más específico y tiene prioridad)
    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<ApiResponse<Void>> tokenInvalido() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ApiResponse<>("TOKEN_INVALIDO", "El token no es válido o ya venció. Inicie sesión de nuevo.",
                        Map.of()));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiResponse<Void>> inesperado(Exception e) {
        // Conservar los errores HTTP del framework en lugar de convertir cada excepción
        // a 500.
        if (e instanceof ErrorResponse respuesta) {
            HttpStatusCode estado = respuesta.getStatusCode();
            if (estado.is5xxServerError())
                log.error("Error HTTP interno", e);
            return ResponseEntity.status(estado).headers(respuesta.getHeaders())
                    .body(new ApiResponse<>("HTTP_" + estado.value(),
                            estado.is5xxServerError() ? "Ocurrio un error interno en el servidor"
                                    : "Error en la solicitud",
                            Map.of()));
        }
        if (e instanceof TypeMismatchException && !(e instanceof ConversionNotSupportedException)) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse<>("HTTP_400", "Parametro de solicitud no valido", Map.of()));
        }
        log.error("Error inesperado al procesar la solicitud", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse<>("HTTP_500", "Ocurrio un error interno en el servidor", Map.of()));
    }
}
