package com.gimnasio.autenticacion.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gimnasio.autenticacion.dto.ApiResponse;
import com.gimnasio.autenticacion.dto.CambiarEstadoRequest;
import com.gimnasio.autenticacion.dto.CrearUsuarioRequest;
import com.gimnasio.autenticacion.dto.EditarUsuarioRequest;
import com.gimnasio.autenticacion.dto.UsuarioCreadoResponse;
import com.gimnasio.autenticacion.dto.UsuarioResponse;
import com.gimnasio.autenticacion.service.UsuarioService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/internal/usuarios")
public class UsuarioInternoController {

    // inyecto la dependencia de usuarioService
    private UsuarioService usuarioService;

    public UsuarioInternoController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // crea la cuenta de un cliente o entrenador
    // @AuthenticationPrincipal: Spring entrega el token ya validado de quien llama
    @PostMapping("/crear")
    public ResponseEntity<ApiResponse<UsuarioCreadoResponse>> crear(@RequestBody @Valid CrearUsuarioRequest datos,
            @AuthenticationPrincipal Jwt jwt) {
        UsuarioCreadoResponse usuarioCreado = usuarioService.crear(datos, jwt);
        ApiResponse<UsuarioCreadoResponse> respuestaExitosa = new ApiResponse<>(usuarioCreado);
        return ResponseEntity.status(HttpStatus.CREATED).body(respuestaExitosa); // 201 Created
    }

    // edita los datos personales de un cliente o entrenador
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UsuarioResponse>> editar(@PathVariable Long id,
            @RequestBody @Valid EditarUsuarioRequest datos, @AuthenticationPrincipal Jwt jwt) {
        UsuarioResponse usuario = usuarioService.editar(id, datos, jwt);
        ApiResponse<UsuarioResponse> respuestaExitosa = new ApiResponse<>(usuario);
        return ResponseEntity.status(HttpStatus.OK).body(respuestaExitosa); // 200 OK
    }

    // activa o desactiva un cliente o entrenador
    @PatchMapping("/{id}/estado")
    public ResponseEntity<ApiResponse<UsuarioResponse>> cambiarEstado(@PathVariable Long id,
            @RequestBody @Valid CambiarEstadoRequest datos, @AuthenticationPrincipal Jwt jwt) {
        UsuarioResponse usuario = usuarioService.cambiarEstado(id, datos, jwt);
        ApiResponse<UsuarioResponse> respuestaExitosa = new ApiResponse<>(usuario);
        return ResponseEntity.status(HttpStatus.OK).body(respuestaExitosa); // 200 OK
    }
}