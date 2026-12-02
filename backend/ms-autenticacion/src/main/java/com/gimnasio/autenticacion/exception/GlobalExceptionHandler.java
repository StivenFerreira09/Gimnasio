package com.gimnasio.autenticacion.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.gimnasio.autenticacion.dto.ApiResponse;

// Maneja los errores de todos los controladores en un solo lugar
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Error 400: algún campo del Request no cumple sus validaciones
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> manejarErroresDeValidacion(MethodArgumentNotValidException ex) {
        // Se arma la lista de errores: campo -> mensaje
        Map<String, String> listaDeErrores = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            listaDeErrores.put(error.getField(), error.getDefaultMessage());
        }
        ApiResponse<Void> respuestaConError = new ApiResponse<>(
                "USUARIO_DATOS_INVALIDOS",
                "No se pudo crear el usuario debido a campos incorrectos.",
                listaDeErrores);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(respuestaConError);
    }

    // Error 409: el correo o el documento ya están registrados
    @ExceptionHandler(DatoDuplicadoException.class)
    public ResponseEntity<ApiResponse<Void>> manejarDatoDuplicado(DatoDuplicadoException ex) {
        // En los detalles va el campo repetido con su mensaje
        Map<String, String> detalles = new HashMap<>();
        detalles.put(ex.getCampo(), ex.getMessage());

        ApiResponse<Void> respuestaConError = new ApiResponse<>(
                "DATO_DUPLICADO",
                ex.getMessage(),
                detalles);

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(respuestaConError);
    }
}