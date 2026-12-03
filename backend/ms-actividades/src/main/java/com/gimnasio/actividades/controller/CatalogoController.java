package com.gimnasio.actividades.controller;

import com.gimnasio.actividades.dto.*;
import com.gimnasio.actividades.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

// RF-31 y RF-32: solo el Administrador gestiona el catalogo de actividades y los espacios.
@RestController @Tag(name="Catalogo de actividades y espacios")
public class CatalogoController {
    private final CatalogoService service; private final Permisos permisos;
    public CatalogoController(CatalogoService service,Permisos permisos) { this.service=service; this.permisos=permisos; }

    @Operation(summary="RF-31 Listar actividades del catalogo") @GetMapping("/catalogo")
    @PreAuthorize("hasAuthority('ACTIVIDAD_GESTIONAR')")
    public ApiResponse<ResultadoConsulta<ActividadRespuesta>> listarActividades(@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
        permisos.exigir(jwt,"ACTIVIDAD_GESTIONAR","Administrador"); return new ApiResponse<>(service.listarActividades());
    }
    @Operation(summary="RF-31 Consultar actividad") @GetMapping("/catalogo/{id}")
    @PreAuthorize("hasAuthority('ACTIVIDAD_GESTIONAR')")
    public ApiResponse<ActividadRespuesta> consultarActividad(@PathVariable Long id,@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
        permisos.exigir(jwt,"ACTIVIDAD_GESTIONAR","Administrador"); return new ApiResponse<>(service.consultarActividad(id));
    }
    @Operation(summary="RF-31 Registrar actividad") @PostMapping("/catalogo") @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('ACTIVIDAD_GESTIONAR')")
    public ApiResponse<ActividadRespuesta> registrarActividad(@Valid @RequestBody ActividadSolicitud datos,@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
        permisos.exigir(jwt,"ACTIVIDAD_GESTIONAR","Administrador"); return new ApiResponse<>(service.registrarActividad(datos));
    }
    @Operation(summary="RF-31 Editar actividad") @PutMapping("/catalogo/{id}")
    @PreAuthorize("hasAuthority('ACTIVIDAD_GESTIONAR')")
    public ApiResponse<ActividadRespuesta> editarActividad(@PathVariable Long id,@Valid @RequestBody ActividadSolicitud datos,@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
        permisos.exigir(jwt,"ACTIVIDAD_GESTIONAR","Administrador"); return new ApiResponse<>(service.editarActividad(id,datos));
    }
    @Operation(summary="RF-31 Activar o desactivar actividad") @PatchMapping("/catalogo/{id}/estado")
    @PreAuthorize("hasAuthority('ACTIVIDAD_GESTIONAR')")
    public ApiResponse<ActividadRespuesta> estadoActividad(@PathVariable Long id,@Valid @RequestBody CambioEstadoActividad datos,@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
        permisos.exigir(jwt,"ACTIVIDAD_GESTIONAR","Administrador"); return new ApiResponse<>(service.cambiarEstadoActividad(id,datos));
    }

    @Operation(summary="RF-32 Listar espacios") @GetMapping("/espacios")
    @PreAuthorize("hasAuthority('ESPACIO_GESTIONAR')")
    public ApiResponse<ResultadoConsulta<EspacioRespuesta>> listarEspacios(@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
        permisos.exigir(jwt,"ESPACIO_GESTIONAR","Administrador"); return new ApiResponse<>(service.listarEspacios());
    }
    @Operation(summary="RF-32 Consultar espacio") @GetMapping("/espacios/{id}")
    @PreAuthorize("hasAuthority('ESPACIO_GESTIONAR')")
    public ApiResponse<EspacioRespuesta> consultarEspacio(@PathVariable Long id,@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
        permisos.exigir(jwt,"ESPACIO_GESTIONAR","Administrador"); return new ApiResponse<>(service.consultarEspacio(id));
    }
    @Operation(summary="RF-32 Registrar espacio") @PostMapping("/espacios") @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('ESPACIO_GESTIONAR')")
    public ApiResponse<EspacioRespuesta> registrarEspacio(@Valid @RequestBody EspacioSolicitud datos,@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
        permisos.exigir(jwt,"ESPACIO_GESTIONAR","Administrador"); return new ApiResponse<>(service.registrarEspacio(datos));
    }
    @Operation(summary="RF-32 Editar espacio") @PutMapping("/espacios/{id}")
    @PreAuthorize("hasAuthority('ESPACIO_GESTIONAR')")
    public ApiResponse<EspacioRespuesta> editarEspacio(@PathVariable Long id,@Valid @RequestBody EspacioSolicitud datos,@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
        permisos.exigir(jwt,"ESPACIO_GESTIONAR","Administrador"); return new ApiResponse<>(service.editarEspacio(id,datos));
    }
}
