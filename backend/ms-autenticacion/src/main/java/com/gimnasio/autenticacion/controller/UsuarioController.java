package com.gimnasio.autenticacion.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gimnasio.autenticacion.dto.ApiResponse;
import com.gimnasio.autenticacion.dto.CambiarRolRequest;
import com.gimnasio.autenticacion.dto.CrearUsuarioRequest;
import com.gimnasio.autenticacion.dto.UsuarioCreadoResponse;
import com.gimnasio.autenticacion.dto.UsuarioResponse;
import com.gimnasio.autenticacion.service.RolService;
import com.gimnasio.autenticacion.service.UsuarioService;

import jakarta.validation.Valid;

// Gestión de usuarios desde el frontend (a través del gateway)
@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    // inyecto la dependencia
    private UsuarioService usuarioService;
    private RolService rolService;

    public UsuarioController(UsuarioService usuarioService, RolService rolService) {
        this.usuarioService = usuarioService;
        this.rolService = rolService;
    }

    // lista todos los usuarios ordenados por nombre
    // usa el mismo permiso de cambiar roles: la pantalla sirve para elegir a quién
    // cambiarle el rol
    @GetMapping
    @PreAuthorize("hasAuthority('ROL_PERMISO_ADMINISTRAR')")
    public ResponseEntity<ApiResponse<List<UsuarioResponse>>> listar() {
        ApiResponse<List<UsuarioResponse>> respuestaExitosa = new ApiResponse<>(usuarioService.listar());
        return ResponseEntity.status(HttpStatus.OK).body(respuestaExitosa); // 200 OK
    }

    // consulta un usuario por su id (pantalla de detalle)
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROL_PERMISO_ADMINISTRAR')")
    public ResponseEntity<ApiResponse<UsuarioResponse>> obtener(@PathVariable Long id) {
        ApiResponse<UsuarioResponse> respuestaExitosa = new ApiResponse<>(usuarioService.obtener(id));
        return ResponseEntity.status(HttpStatus.OK).body(respuestaExitosa); // 200 OK
    }

    // registra un Administrador o Recepcionista
    // @PreAuthorize: antes de entrar al método, Spring revisa que el token tenga
    // ese permiso
    @PostMapping("/administrativos")
    @PreAuthorize("hasAuthority('USUARIO_ADMINISTRATIVO_REGISTRAR')")
    public ResponseEntity<ApiResponse<UsuarioCreadoResponse>> crearAdministrativo(
            @RequestBody @Valid CrearUsuarioRequest datos) {
        UsuarioCreadoResponse usuarioCreado = usuarioService.crearAdministrativo(datos);
        ApiResponse<UsuarioCreadoResponse> respuestaExitosa = new ApiResponse<>(usuarioCreado);
        return ResponseEntity.status(HttpStatus.CREATED).body(respuestaExitosa); // 201 Created
    }

    // cambia el rol de un usuario
    @PutMapping("/{id}/rol")
    @PreAuthorize("hasAuthority('ROL_PERMISO_ADMINISTRAR')")
    public ResponseEntity<ApiResponse<UsuarioResponse>> cambiarRol(@PathVariable Long id,
            @RequestBody @Valid CambiarRolRequest datos, @AuthenticationPrincipal Jwt jwt) {
        UsuarioResponse usuario = rolService.cambiarRolUsuario(id, datos, jwt);
        ApiResponse<UsuarioResponse> respuestaExitosa = new ApiResponse<>(usuario);
        return ResponseEntity.status(HttpStatus.OK).body(respuestaExitosa); // 200 OK
    }
}