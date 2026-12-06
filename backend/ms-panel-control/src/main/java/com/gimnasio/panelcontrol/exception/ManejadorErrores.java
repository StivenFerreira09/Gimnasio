package com.gimnasio.panelcontrol.exception;

import java.util.*;
import com.gimnasio.panelcontrol.dto.ApiResponse;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ManejadorErrores {
    // Logger para registrar en consola los errores inesperados (500)
    private static final Logger log = LoggerFactory.getLogger(ManejadorErrores.class);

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
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse<>("TOKEN_INVALIDO",
                "El token no es válido o ya venció. Inicie sesión de nuevo.", Map.of()));
    }

    // Error 403: el usuario no tiene el permiso que exige @PreAuthorize
    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<ApiResponse<Void>> accesoDenegado() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ApiResponse<>("ACCESO_DENEGADO", "No tiene permiso para realizar esta operación.", Map.of()));
    }

    // Error 400: un dato de la URL no tiene el tipo correcto (por ejemplo, texto
    // donde va un número)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<ApiResponse<Void>> tipoInvalido(MethodArgumentTypeMismatchException e) {
        return ResponseEntity.badRequest()
                .body(new ApiResponse<>("PARAMETRO_INVALIDO", "Un dato de la ruta no tiene el formato esperado.",
                        Map.of(e.getName(), "El valor no tiene el formato esperado")));
    }

    // Cualquier otro error. Los errores estándar de Spring (ruta inexistente 404,
    // método no permitido 405...)
    // ya traen su propio código: se respeta. El resto se registra en consola y se
    // responde como 500
    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiResponse<Void>> inesperado(Exception e) {
        if (e instanceof ErrorResponse respuesta) {
            int codigo = respuesta.getStatusCode().value();
            return ResponseEntity.status(codigo)
                    .body(new ApiResponse<>("HTTP_" + codigo, "No se pudo procesar la solicitud.", Map.of()));
        }
        log.error("Error inesperado", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                new ApiResponse<>("ERROR_INTERNO", "Ocurrió un error interno. Intente de nuevo más tarde.", Map.of()));
    }
}