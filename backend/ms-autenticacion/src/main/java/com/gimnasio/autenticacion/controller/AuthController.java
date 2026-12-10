package com.gimnasio.autenticacion.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.gimnasio.autenticacion.dto.ApiResponse;
import com.gimnasio.autenticacion.dto.LoginRequest;
import com.gimnasio.autenticacion.dto.LoginResponse;
import com.gimnasio.autenticacion.dto.UsuarioResponse;
import com.gimnasio.autenticacion.service.AuthService;
import com.gimnasio.autenticacion.service.UsuarioService;

import jakarta.validation.Valid;

// Inicio de sesión y datos del usuario que tiene la sesión iniciada
@RestController
public class AuthController {

    // inyecto las dependencias que necesita el controlador
    private AuthService authService;
    private UsuarioService usuarioService;

    public AuthController(AuthService authService, UsuarioService usuarioService) {
        this.authService = authService;
        this.usuarioService = usuarioService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@RequestBody @Valid LoginRequest datos) {
        LoginResponse respuesta = authService.login(datos);
        ApiResponse<LoginResponse> respuestaExitosa = new ApiResponse<>(respuesta);
        return ResponseEntity.status(HttpStatus.OK).body(respuestaExitosa); // 200 OK
    }

    // Datos personales de quien tiene la sesión iniciada (pantalla "Mi información").
    // No exige un permiso: solo el token, y el id sale del token (sub), así que
    // cada usuario solo puede ver su propia información (RES-09)
    @GetMapping("/perfil")
    public ResponseEntity<ApiResponse<UsuarioResponse>> perfil(@AuthenticationPrincipal Jwt jwt) {
        Long idUsuario = Long.valueOf(jwt.getSubject());
        ApiResponse<UsuarioResponse> respuestaExitosa = new ApiResponse<>(usuarioService.obtener(idUsuario));
        return ResponseEntity.status(HttpStatus.OK).body(respuestaExitosa); // 200 OK
    }
}