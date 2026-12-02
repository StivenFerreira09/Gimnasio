package com.gimnasio.autenticacion.controller;

import com.gimnasio.autenticacion.dto.CrearUsuarioRequest;
import com.gimnasio.autenticacion.dto.UsuarioCreadoResponse;
import com.gimnasio.autenticacion.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioInternoController {

    private final UsuarioService usuarioService;

    public UsuarioInternoController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping("crear")
    public ResponseEntity<UsuarioCreadoResponse> crear(@Valid @RequestBody CrearUsuarioRequest request) {
        UsuarioCreadoResponse respuesta = usuarioService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }
}