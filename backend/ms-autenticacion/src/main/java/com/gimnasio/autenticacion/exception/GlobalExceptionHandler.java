package com.gimnasio.autenticacion.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.gimnasio.autenticacion.dto.ApiResponse;

// Maneja los errores de todos los controladores en un solo lugar
@RestControllerAdvice
public class GlobalExceptionHandler {

        // Logger para registrar en consola los errores inesperados (500)
        private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

        // Error 400: algún campo del Request no cumple sus validaciones
        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ApiResponse<Void>> manejarErroresDeValidacion(MethodArgumentNotValidException ex) {
                // Se arma la lista de errores: campo -> mensaje
                Map<String, String> listaDeErrores = new HashMap<>();
                for (FieldError error : ex.getBindingResult().getFieldErrors()) {
                        listaDeErrores.put(error.getField(), error.getDefaultMessage());
                }
                ApiResponse<Void> respuestaConError = new ApiResponse<>(
                                "DATOS_INVALIDOS",
                                "La petición tiene campos incorrectos.",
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

        // Error 503: ms-notificaciones no pudo enviar el correo.
        // La causa (conexión, clave interna, servidor de correo) queda en la consola
        @ExceptionHandler(CorreoNoEnviadoException.class)
        public ResponseEntity<ApiResponse<Void>> manejarCorreoNoEnviado(CorreoNoEnviadoException ex) {
                log.error("No se pudo enviar el correo con ms-notificaciones", ex.getCause());
                ApiResponse<Void> respuestaConError = new ApiResponse<>(
                                "CORREO_NO_ENVIADO",
                                ex.getMessage(),
                                new HashMap<>());

                return ResponseEntity
                                .status(HttpStatus.SERVICE_UNAVAILABLE)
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

        // Error 400: el JSON está mal escrito o trae un valor imposible
        @ExceptionHandler(HttpMessageNotReadableException.class)
        public ResponseEntity<ApiResponse<Void>> manejarJsonInvalido(HttpMessageNotReadableException ex) {
                ApiResponse<Void> respuestaConError = new ApiResponse<>(
                                "JSON_INVALIDO",
                                "El cuerpo de la petición no es válido.",
                                new HashMap<>());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(respuestaConError);
        }

        // Error 400: un dato de la URL no tiene el tipo correcto
        @ExceptionHandler(MethodArgumentTypeMismatchException.class)
        public ResponseEntity<ApiResponse<Void>> manejarTipoInvalido(MethodArgumentTypeMismatchException ex) {
                Map<String, String> detalles = new HashMap<>();
                detalles.put(ex.getName(), "El valor no tiene el formato esperado");
                ApiResponse<Void> respuestaConError = new ApiResponse<>(
                                "PARAMETRO_INVALIDO",
                                "Un dato de la ruta no tiene el formato esperado.",
                                detalles);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(respuestaConError);
        }

        // Error 401: la petición no trae token.
        // Llega desde ManejadorErroresSeguridad (paquete config), porque ocurre en los
        // filtros de seguridad
        @ExceptionHandler(InsufficientAuthenticationException.class)
        public ResponseEntity<ApiResponse<Void>> manejarTokenRequerido(InsufficientAuthenticationException ex) {
                ApiResponse<Void> respuestaConError = new ApiResponse<>(
                                "TOKEN_REQUERIDO",
                                "Debe iniciar sesión para acceder a esta ruta.",
                                new HashMap<>());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(respuestaConError);
        }

        // Error 401: el token tiene una firma inválida, fue alterado o ya venció.
        // Atrapa cualquier otro error de autenticación (el de arriba es más específico
        // y tiene prioridad)
        @ExceptionHandler(AuthenticationException.class)
        public ResponseEntity<ApiResponse<Void>> manejarTokenInvalido(AuthenticationException ex) {
                ApiResponse<Void> respuestaConError = new ApiResponse<>(
                                "TOKEN_INVALIDO",
                                "El token no es válido o ya venció. Inicie sesión de nuevo.",
                                new HashMap<>());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(respuestaConError);
        }

        // Error 403: el usuario no tiene el permiso que exige la operación
        @ExceptionHandler(AccessDeniedException.class)
        public ResponseEntity<ApiResponse<Void>> manejarAccesoDenegado(AccessDeniedException ex) {
                ApiResponse<Void> respuestaConError = new ApiResponse<>(
                                "ACCESO_DENEGADO",
                                "No tiene permiso para realizar esta operación.",
                                new HashMap<>());
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(respuestaConError);
        }

        // Error 404: la ruta no existe
        @ExceptionHandler(NoResourceFoundException.class)
        public ResponseEntity<ApiResponse<Void>> manejarRutaNoEncontrada(NoResourceFoundException ex) {
                ApiResponse<Void> respuestaConError = new ApiResponse<>(
                                "RUTA_NO_ENCONTRADA",
                                "La ruta solicitada no existe.",
                                new HashMap<>());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuestaConError);
        }

        // Error 405: la ruta existe, pero no con ese método
        @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
        public ResponseEntity<ApiResponse<Void>> manejarMetodoNoPermitido(HttpRequestMethodNotSupportedException ex) {
                ApiResponse<Void> respuestaConError = new ApiResponse<>(
                                "METODO_NO_PERMITIDO",
                                "El método " + ex.getMethod() + " no está permitido en esta ruta.",
                                new HashMap<>());
                return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(respuestaConError);
        }

        // Error 409: la base rechazó el registro por una restricción
        @ExceptionHandler(DataIntegrityViolationException.class)
        public ResponseEntity<ApiResponse<Void>> manejarIntegridad(DataIntegrityViolationException ex) {
                ApiResponse<Void> respuestaConError = new ApiResponse<>(
                                "CONFLICTO_DE_DATOS",
                                "El registro entra en conflicto con datos existentes.",
                                new HashMap<>());
                return ResponseEntity.status(HttpStatus.CONFLICT).body(respuestaConError);
        }

        // Error 500: cualquier otro error. Se registra completo en la consola,
        // pero al cliente no se le muestran detalles internos
        @ExceptionHandler(Exception.class)
        public ResponseEntity<ApiResponse<Void>> manejarErrorInesperado(Exception ex) {
                log.error("Error inesperado", ex);
                ApiResponse<Void> respuestaConError = new ApiResponse<>(
                                "ERROR_INTERNO",
                                "Ocurrió un error interno. Intente de nuevo más tarde.",
                                new HashMap<>());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(respuestaConError);
        }

        // Error 404: no existe el rol o el permiso buscado
        @ExceptionHandler(RecursoNoEncontradoException.class)
        public ResponseEntity<ApiResponse<Void>> manejarRecursoNoEncontrado(RecursoNoEncontradoException ex) {
                ApiResponse<Void> respuestaConError = new ApiResponse<>(
                                "RECURSO_NO_ENCONTRADO",
                                ex.getMessage(),
                                new HashMap<>());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuestaConError);
        }

        // Error 400: se intentó quitar o asignar un permiso exclusivo del Administrador
        @ExceptionHandler(PermisoExclusivoException.class)
        public ResponseEntity<ApiResponse<Void>> manejarPermisoExclusivo(PermisoExclusivoException ex) {
                ApiResponse<Void> respuestaConError = new ApiResponse<>(
                                "PERMISO_EXCLUSIVO",
                                ex.getMessage(),
                                new HashMap<>());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(respuestaConError);
        }

        // Error 400: el usuario intentó cambiar su propio rol
        @ExceptionHandler(CambioRolPropioException.class)
        public ResponseEntity<ApiResponse<Void>> manejarCambioRolPropio(CambioRolPropioException ex) {
                ApiResponse<Void> respuestaConError = new ApiResponse<>(
                                "CAMBIO_ROL_PROPIO",
                                ex.getMessage(),
                                new HashMap<>());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(respuestaConError);
        }
}