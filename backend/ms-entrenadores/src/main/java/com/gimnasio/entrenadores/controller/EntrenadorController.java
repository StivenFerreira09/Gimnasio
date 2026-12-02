package com.gimnasio.entrenadores.controller;

import com.gimnasio.entrenadores.dto.*;
import com.gimnasio.entrenadores.service.*;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
@RestController @Tag(name="Entrenadores")
public class EntrenadorController {
     private final EntrenadorService service; private final Permisos permisos;
     public EntrenadorController(EntrenadorService service,Permisos permisos) { this.service=service;this.permisos=permisos; }
     @Operation(summary="RF-20 Registrar entrenador") @PostMapping("/") @ResponseStatus(HttpStatus.CREATED)
     @PreAuthorize("hasAuthority('ENTRENADOR_REGISTRAR')")
     public ApiResponse<FichaUsuario> registrar(@Valid @RequestBody DatosUsuario datos,@io.swagger.v3.oas.annotations.Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
         permisos.exigir(jwt,"ENTRENADOR_REGISTRAR","Administrador","Recepcionista"); return new ApiResponse<>(service.registrar(datos,jwt.getTokenValue()));
     }
     @Operation(summary="RF-22 Listar entrenadores") @GetMapping("/")
     @PreAuthorize("hasAuthority('ENTRENADOR_CONSULTAR')")
     public ApiResponse<ResultadoConsulta<FichaUsuario>> listar(@io.swagger.v3.oas.annotations.Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
         permisos.exigir(jwt,"ENTRENADOR_CONSULTAR","Administrador","Recepcionista"); return new ApiResponse<>(service.listar());
     }
     @Operation(summary="RF-22 Consultar entrenador") @GetMapping("/{id}")
     @PreAuthorize("hasAuthority('ENTRENADOR_CONSULTAR')")
     public ApiResponse<FichaUsuario> consultar(@PathVariable Long id,@io.swagger.v3.oas.annotations.Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
         permisos.exigir(jwt,"ENTRENADOR_CONSULTAR","Administrador","Recepcionista"); return new ApiResponse<>(service.consultar(id));
     }
     @Operation(summary="RF-21 Editar entrenador", description="Pendiente del contrato de autenticacion; devuelve 503 si no esta configurado.") @PutMapping("/{id}")
     @PreAuthorize("hasAuthority('ENTRENADOR_EDITAR')")
     public ApiResponse<FichaUsuario> editar(@PathVariable Long id,@Valid @RequestBody DatosUsuario datos,@io.swagger.v3.oas.annotations.Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
         permisos.exigir(jwt,"ENTRENADOR_EDITAR","Administrador"); return new ApiResponse<>(service.editar(id,datos,jwt.getTokenValue()));
     }
     @Operation(summary="RF-35 Activar o desactivar entrenador", description="Pendiente del contrato de autenticacion; devuelve 503 si no esta configurado.") @PatchMapping("/{id}/estado")
     @PreAuthorize("hasAuthority('ENTRENADOR_CAMBIAR_ESTADO')")
     public ApiResponse<FichaUsuario> estado(@PathVariable Long id,@Valid @RequestBody CambioEstado datos,@io.swagger.v3.oas.annotations.Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
         permisos.exigir(jwt,"ENTRENADOR_CAMBIAR_ESTADO","Administrador"); return new ApiResponse<>(service.estado(id,datos,jwt.getTokenValue()));
     }

     @Operation(summary="RF-23 Consultar entrenador asignado") @GetMapping("/programaciones/{id}/asignado")
     @PreAuthorize("hasAuthority('ENTRENADOR_CONSULTAR_ASIGNADO')")
     public ApiResponse<EntrenadorAsignado> asignado(@PathVariable Long id,@io.swagger.v3.oas.annotations.Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
         permisos.exigir(jwt,"ENTRENADOR_CONSULTAR_ASIGNADO","Administrador","Recepcionista","Cliente"); return new ApiResponse<>(service.asignado(id));
     }
}
