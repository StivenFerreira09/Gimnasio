package com.gimnasio.autenticacion.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.gimnasio.autenticacion.dto.ApiResponse;
import com.gimnasio.autenticacion.dto.LoginRequest;
import com.gimnasio.autenticacion.dto.LoginResponse;
import com.gimnasio.autenticacion.service.AuthService;

import jakarta.validation.Valid;

// Inicio de sesión
@RestController
public class AuthController {

    // inyecto la dependencia de authService
    private AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@RequestBody @Valid LoginRequest datos) {
        LoginResponse respuesta = authService.login(datos);
        ApiResponse<LoginResponse> respuestaExitosa = new ApiResponse<>(respuesta);
        return ResponseEntity.status(HttpStatus.OK).body(respuestaExitosa); // 200 OK
    }
}