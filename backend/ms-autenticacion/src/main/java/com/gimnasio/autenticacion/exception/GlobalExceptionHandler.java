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

        // Error 400: se pidió un rol que esta operación no permite
        @ExceptionHandler(RolNoPermitidoException.class)
        public ResponseEntity<ApiResponse<Void>> manejarRolNoPermitido(RolNoPermitidoException ex) {
                Map<String, String> detalles = new HashMap<>();
                detalles.put("rol", ex.getMessage());

                ApiResponse<Void> respuestaConError = new ApiResponse<>(
                                "ROL_NO_PERMITIDO",
                                ex.getMessage(),
                                detalles);

                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .body(respuestaConError);
        }

        // Error 404: no existe un usuario con ese id
        @ExceptionHandler(UsuarioNoEncontradoException.class)
        public ResponseEntity<ApiResponse<Void>> manejarUsuarioNoEncontrado(UsuarioNoEncontradoException ex) {
                ApiResponse<Void> respuestaConError = new ApiResponse<>(
                                "USUARIO_NO_ENCONTRADO",
                                ex.getMessage(),
                                new HashMap<>());

                return ResponseEntity
                                .status(HttpStatus.NOT_FOUND)
                                .body(respuestaConError);
        }

        // Error 400: el enlace no existe, ya se usó o venció
        @ExceptionHandler(EnlaceInvalidoException.class)
        public ResponseEntity<ApiResponse<Void>> manejarEnlaceInvalido(EnlaceInvalidoException ex) {
                ApiResponse<Void> respuestaConError = new ApiResponse<>(
                                "ENLACE_INVALIDO",
                                ex.getMessage(),
                                new HashMap<>());

                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .body(respuestaConError);
        }

        // Error 400: la contraseña y su confirmación no coinciden
        @ExceptionHandler(ContrasenasNoCoincidenException.class)
        public ResponseEntity<ApiResponse<Void>> manejarContrasenasNoCoinciden(ContrasenasNoCoincidenException ex) {
                Map<String, String> detalles = new HashMap<>();
                detalles.put("confirmacion", ex.getMessage());

                ApiResponse<Void> respuestaConError = new ApiResponse<>(
                                "CONTRASENAS_NO_COINCIDEN",
                                ex.getMessage(),
                                detalles);

                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .body(respuestaConError);
        }

        // Error 401: correo o contraseña incorrectos, o el usuario aún no creó su
        // contraseña
        @ExceptionHandler(CredencialesInvalidasException.class)
        public ResponseEntity<ApiResponse<Void>> manejarCredencialesInvalidas(CredencialesInvalidasException ex) {
                ApiResponse<Void> respuestaConError = new ApiResponse<>(
                                "CREDENCIALES_INVALIDAS",
                                ex.getMessage(),
                                new HashMap<>());

                return ResponseEntity
                                .status(HttpStatus.UNAUTHORIZED)
                                .body(respuestaConError);
        }

        // Error 403: la cuenta está inactiva
        @ExceptionHandler(UsuarioInactivoException.class)
        public ResponseEntity<ApiResponse<Void>> manejarUsuarioInactivo(UsuarioInactivoException ex) {
                ApiResponse<Void> respuestaConError = new ApiResponse<>(
                                "USUARIO_INACTIVO",
                                ex.getMessage(),
                                new HashMap<>());

                return ResponseEntity
                                .status(HttpStatus.FORBIDDEN)
                                .body(respuestaConError);
        }

        // Error 404: el correo no corresponde a ninguna cuenta
        @ExceptionHandler(IdentidadNoVerificadaException.class)
        public ResponseEntity<ApiResponse<Void>> manejarIdentidadNoVerificada(IdentidadNoVerificadaException ex) {
                ApiResponse<Void> respuestaConError = new ApiResponse<>(
                                "IDENTIDAD_NO_VERIFICADA",
                                ex.getMessage(),
                                new HashMap<>());

                return ResponseEntity
                                .status(HttpStatus.NOT_FOUND)
                                .body(respuestaConError);
        }

        // Error 400: no hay un código vigente
        @ExceptionHandler(CodigoInvalidoException.class)
        public ResponseEntity<ApiResponse<Void>> manejarCodigoInvalido(CodigoInvalidoException ex) {
                ApiResponse<Void> respuestaConError = new ApiResponse<>(
                                "CODIGO_INVALIDO",
                                ex.getMessage(),
                                new HashMap<>());

                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .body(respuestaConError);
        }

        // Error 400: el código no coincide, pero aún quedan intentos
        @ExceptionHandler(CodigoIncorrectoException.class)
        public ResponseEntity<ApiResponse<Void>> manejarCodigoIncorrecto(CodigoIncorrectoException ex) {
                Map<String, String> detalles = new HashMap<>();
                detalles.put("codigo", ex.getMessage());

                ApiResponse<Void> respuestaConError = new ApiResponse<>(
                                "CODIGO_INCORRECTO",
                                ex.getMessage(),
                                detalles);

                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .body(respuestaConError);
        }
}