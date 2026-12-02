package com.gimnasio.clientes.controller;

import com.gimnasio.clientes.dto.*;
import com.gimnasio.clientes.service.*;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
@RestController @Tag(name="Clientes")
public class ClienteController {
     private final ClienteService service; private final Permisos permisos;
     public ClienteController(ClienteService service,Permisos permisos) { this.service=service;this.permisos=permisos; }
     @Operation(summary="RF-01 Registrar cliente") @PostMapping("/") @ResponseStatus(HttpStatus.CREATED)
     @PreAuthorize("hasAuthority('CLIENTE_REGISTRAR')")
     public ApiResponse<FichaUsuario> registrar(@Valid @RequestBody DatosUsuario datos,@io.swagger.v3.oas.annotations.Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
         permisos.exigir(jwt,"CLIENTE_REGISTRAR","Administrador","Recepcionista"); return new ApiResponse<>(service.registrar(datos,jwt.getTokenValue()));
     }
     @Operation(summary="RF-02 Listar clientes") @GetMapping("/")
     @PreAuthorize("hasAuthority('CLIENTE_CONSULTAR')")
     public ApiResponse<ResultadoConsulta<FichaUsuario>> listar(@io.swagger.v3.oas.annotations.Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
         permisos.exigir(jwt,"CLIENTE_CONSULTAR","Administrador","Recepcionista"); return new ApiResponse<>(service.listar());
     }
     @Operation(summary="RF-02 Consultar cliente") @GetMapping("/{id}")
     @PreAuthorize("hasAuthority('CLIENTE_CONSULTAR')")
     public ApiResponse<FichaUsuario> consultar(@PathVariable Long id,@io.swagger.v3.oas.annotations.Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
         permisos.exigir(jwt,"CLIENTE_CONSULTAR","Administrador","Recepcionista"); return new ApiResponse<>(service.consultar(id));
     }
     @Operation(summary="RF-04 Editar cliente", description="Pendiente del contrato de autenticacion; devuelve 503 si no esta configurado.") @PutMapping("/{id}")
     @PreAuthorize("hasAuthority('CLIENTE_EDITAR')")
     public ApiResponse<FichaUsuario> editar(@PathVariable Long id,@Valid @RequestBody DatosUsuario datos,@io.swagger.v3.oas.annotations.Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
         permisos.exigir(jwt,"CLIENTE_EDITAR","Administrador","Recepcionista"); return new ApiResponse<>(service.editar(id,datos,jwt.getTokenValue()));
     }
     @Operation(summary="RF-05 Activar o desactivar cliente", description="Pendiente del contrato de autenticacion; devuelve 503 si no esta configurado.") @PatchMapping("/{id}/estado")
     @PreAuthorize("hasAuthority('CLIENTE_CAMBIAR_ESTADO')")
     public ApiResponse<FichaUsuario> estado(@PathVariable Long id,@Valid @RequestBody CambioEstado datos,@io.swagger.v3.oas.annotations.Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
         permisos.exigir(jwt,"CLIENTE_CAMBIAR_ESTADO","Administrador"); return new ApiResponse<>(service.estado(id,datos,jwt.getTokenValue()));
     }

     @Operation(summary="RF-03 Buscar por nombre o documento") @GetMapping("/buscar")
     @PreAuthorize("hasAuthority('CLIENTE_BUSCAR')")
     public ApiResponse<ResultadoConsulta<FichaUsuario>> buscar(@RequestParam("criterio") String criterio,@io.swagger.v3.oas.annotations.Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
         permisos.exigir(jwt,"CLIENTE_BUSCAR","Administrador","Recepcionista"); return new ApiResponse<>(service.buscar(criterio));
     }
}
