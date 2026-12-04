package com.gimnasio.autenticacion.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gimnasio.autenticacion.dto.ApiResponse;
import com.gimnasio.autenticacion.dto.CrearUsuarioRequest;
import com.gimnasio.autenticacion.dto.UsuarioCreadoResponse;
import com.gimnasio.autenticacion.service.UsuarioService;

import jakarta.validation.Valid;

// Gestión de usuarios desde el frontend (a través del gateway)
@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    // inyecto la dependencia de usuarioService
    private UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // registra un Administrador o Recepcionista
    // @PreAuthorize: antes de entrar al método, Spring revisa que el token tenga
    // ese permiso
    // Si no lo tiene, responde 403 (ACCESO_DENEGADO).
    @PostMapping("/administrativos")
    @PreAuthorize("hasAuthority('USUARIO_ADMINISTRATIVO_REGISTRAR')")
    public ResponseEntity<ApiResponse<UsuarioCreadoResponse>> crearAdministrativo(
            @RequestBody @Valid CrearUsuarioRequest datos) {
        UsuarioCreadoResponse usuarioCreado = usuarioService.crearAdministrativo(datos);
        ApiResponse<UsuarioCreadoResponse> respuestaExitosa = new ApiResponse<>(usuarioCreado);
        return ResponseEntity.status(HttpStatus.CREATED).body(respuestaExitosa); // 201 Created
    }
}