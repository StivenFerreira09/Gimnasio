package com.gimnasio.autenticacion.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.gimnasio.autenticacion.dto.ActualizarPermisosRequest;
import com.gimnasio.autenticacion.dto.ApiResponse;
import com.gimnasio.autenticacion.dto.PermisoResponse;
import com.gimnasio.autenticacion.dto.RolResponse;
import com.gimnasio.autenticacion.service.RolService;

import jakarta.validation.Valid;

// Roles y permisos
@RestController
public class RolController {

    // inyecto la dependencia de rolService
    private RolService rolService;

    public RolController(RolService rolService) {
        this.rolService = rolService;
    }

    // lista los roles con sus permisos
    @GetMapping("/roles")
    @PreAuthorize("hasAuthority('ROL_PERMISO_ADMINISTRAR')")
    public ResponseEntity<ApiResponse<List<RolResponse>>> listarRoles() {
        ApiResponse<List<RolResponse>> respuestaExitosa = new ApiResponse<>(rolService.listarRoles());
        return ResponseEntity.status(HttpStatus.OK).body(respuestaExitosa); // 200 OK
    }

    // lista todos los permisos del sistema
    @GetMapping("/permisos")
    @PreAuthorize("hasAuthority('ROL_PERMISO_ADMINISTRAR')")
    public ResponseEntity<ApiResponse<List<PermisoResponse>>> listarPermisos() {
        ApiResponse<List<PermisoResponse>> respuestaExitosa = new ApiResponse<>(rolService.listarPermisos());
        return ResponseEntity.status(HttpStatus.OK).body(respuestaExitosa); // 200 OK
    }

    // reemplaza los permisos de un rol
    @PutMapping("/roles/{id}/permisos")
    @PreAuthorize("hasAuthority('ROL_PERMISO_ADMINISTRAR')")
    public ResponseEntity<ApiResponse<RolResponse>> actualizarPermisos(@PathVariable Long id,
            @RequestBody @Valid ActualizarPermisosRequest datos) {
        RolResponse rol = rolService.actualizarPermisos(id, datos);
        ApiResponse<RolResponse> respuestaExitosa = new ApiResponse<>(rol);
        return ResponseEntity.status(HttpStatus.OK).body(respuestaExitosa); // 200 OK
    }
}