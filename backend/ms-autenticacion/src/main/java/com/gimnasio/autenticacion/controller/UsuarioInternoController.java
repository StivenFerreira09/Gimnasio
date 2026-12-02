package com.gimnasio.autenticacion.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gimnasio.autenticacion.dto.ApiResponse;
import com.gimnasio.autenticacion.dto.CrearUsuarioRequest;
import com.gimnasio.autenticacion.dto.UsuarioCreadoResponse;
import com.gimnasio.autenticacion.service.UsuarioService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioInternoController {

    private UsuarioService usuarioService;

    public UsuarioInternoController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // crea la cuenta de un cliente o entrenador
    @PostMapping("/crear")
    public ResponseEntity<ApiResponse<UsuarioCreadoResponse>> crear(@RequestBody @Valid CrearUsuarioRequest datos) {
        UsuarioCreadoResponse usuarioCreado = usuarioService.crear(datos);
        ApiResponse<UsuarioCreadoResponse> respuestaExitosa = new ApiResponse<>(usuarioCreado);
        return ResponseEntity.status(HttpStatus.CREATED).body(respuestaExitosa); // 201 Created
    }
}