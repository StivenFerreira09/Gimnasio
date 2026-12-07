package com.gimnasio.autenticacion.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gimnasio.autenticacion.dto.ApiResponse;
import com.gimnasio.autenticacion.dto.CrearContrasenaRequest;
import com.gimnasio.autenticacion.dto.RestablecerContrasenaRequest;
import com.gimnasio.autenticacion.dto.SolicitarCodigoRequest;
import com.gimnasio.autenticacion.dto.VerificarCodigoRequest;
import com.gimnasio.autenticacion.service.ContrasenaService;

import jakarta.validation.Valid;

// Endpoints de contraseña. Los llama el frontend a través del gateway
@RestController
@RequestMapping("/contrasena")
public class ContrasenaController {

    // inyecto la dependencia de contrasenaService
    private ContrasenaService contrasenaService;

    public ContrasenaController(ContrasenaService contrasenaService) {
        this.contrasenaService = contrasenaService;
    }

    // crea la contraseña con el token del enlace
    @PostMapping("/crear")
    public ResponseEntity<ApiResponse<String>> crear(@RequestBody @Valid CrearContrasenaRequest datos) {
        contrasenaService.crearContrasena(datos);
        ApiResponse<String> respuestaExitosa = new ApiResponse<>(
                "Contraseña creada correctamente. Ya puede iniciar sesión.");
        return ResponseEntity.status(HttpStatus.OK).body(respuestaExitosa); // 200 OK
    }

    // genera el código de recuperación
    @PostMapping("/recuperar/solicitar")
    public ResponseEntity<ApiResponse<String>> solicitarCodigo(@RequestBody @Valid SolicitarCodigoRequest datos) {
        contrasenaService.solicitarCodigo(datos);
        ApiResponse<String> respuestaExitosa = new ApiResponse<>(
                "Se envió un código de verificación al correo registrado. Vence en 15 minutos.");
        return ResponseEntity.status(HttpStatus.OK).body(respuestaExitosa); // 200 OK
    }

    // verifica el código sin cambiar la contraseña (paso 2 del frontend)
    @PostMapping("/recuperar/verificar")
    public ResponseEntity<ApiResponse<String>> verificarCodigo(@RequestBody @Valid VerificarCodigoRequest datos) {
        contrasenaService.verificarCodigo(datos);
        ApiResponse<String> respuestaExitosa = new ApiResponse<>(
                "Código verificado. Ya puede crear la nueva contraseña.");
        return ResponseEntity.status(HttpStatus.OK).body(respuestaExitosa); // 200 OK
    }

    // cambia la contraseña con el código
    @PostMapping("/recuperar/restablecer")
    public ResponseEntity<ApiResponse<String>> restablecer(@RequestBody @Valid RestablecerContrasenaRequest datos) {
        contrasenaService.restablecerContrasena(datos);
        ApiResponse<String> respuestaExitosa = new ApiResponse<>(
                "Contraseña actualizada correctamente. Ya puede iniciar sesión.");
        return ResponseEntity.status(HttpStatus.OK).body(respuestaExitosa); // 200 OK
    }
}