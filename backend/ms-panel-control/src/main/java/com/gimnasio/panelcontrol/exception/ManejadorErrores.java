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
@RestControllerAdvice
public class ManejadorErrores {
     @ExceptionHandler(ResponseStatusException.class)
     ResponseEntity<ApiResponse<Void>> regla(ResponseStatusException e) { return ResponseEntity.status(e.getStatusCode()).body(new ApiResponse<>("HTTP_"+e.getStatusCode().value(),Objects.requireNonNullElse(e.getReason(),"Error en la solicitud"),Map.of())); }
     @ExceptionHandler(MethodArgumentNotValidException.class)
     ResponseEntity<ApiResponse<Void>> validacion(MethodArgumentNotValidException e) {
         Map<String,String> campos=new LinkedHashMap<>(); e.getBindingResult().getFieldErrors().forEach(f->campos.putIfAbsent(f.getField(),Objects.requireNonNullElse(f.getDefaultMessage(),"Dato invalido")));
         return ResponseEntity.badRequest().body(new ApiResponse<>("DATOS_INVALIDOS","Revise los datos enviados",campos));
     }
     @ExceptionHandler(HttpMessageNotReadableException.class)
     ResponseEntity<ApiResponse<Void>> json() { return ResponseEntity.badRequest().body(new ApiResponse<>("JSON_INVALIDO","JSON o valor no valido",Map.of())); }
     @ExceptionHandler(DataIntegrityViolationException.class)
     ResponseEntity<ApiResponse<Void>> integridad() { return ResponseEntity.status(409).body(new ApiResponse<>("CONFLICTO_INTEGRIDAD","Conflicto de integridad en la base de datos",Map.of())); }
     @ExceptionHandler(DataAccessException.class)
     ResponseEntity<ApiResponse<Void>> datos() { return ResponseEntity.status(503).body(new ApiResponse<>("BASE_DATOS_NO_DISPONIBLE","No se pudo consultar la base de datos",Map.of())); }
}
