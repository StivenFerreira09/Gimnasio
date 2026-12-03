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

@RestController @Tag(name="Programacion de actividades")
public class ProgramacionController {
    private final ProgramacionService service; private final Permisos permisos;
    public ProgramacionController(ProgramacionService service,Permisos permisos) { this.service=service; this.permisos=permisos; }

    @Operation(summary="RF-14 Consultar actividades programadas",
        description="Si consulta un Cliente, cada programacion indica si esta incluida en su membresia y cuantas inscripciones le quedan.")
    @GetMapping("/programaciones")
    @PreAuthorize("hasAuthority('PROGRAMACION_CONSULTAR')")
    public ApiResponse<ResultadoConsulta<ProgramacionDetalle>> listar(@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
        permisos.exigir(jwt,"PROGRAMACION_CONSULTAR","Administrador","Recepcionista","Cliente");
        Long cliente=permisos.esRol(jwt,"Cliente") ? permisos.idUsuario(jwt) : null;
        return new ApiResponse<>(service.listar(cliente));
    }

    @Operation(summary="RF-14 Consultar una programacion") @GetMapping("/programaciones/{id}")
    @PreAuthorize("hasAuthority('PROGRAMACION_CONSULTAR')")
    public ApiResponse<ProgramacionDetalle> consultar(@PathVariable Long id,@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
        permisos.exigir(jwt,"PROGRAMACION_CONSULTAR","Administrador","Recepcionista","Cliente"); return new ApiResponse<>(service.consultar(id));
    }

    @Operation(summary="RF-12 Programar actividad") @PostMapping("/programaciones") @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('PROGRAMACION_CREAR')")
    public ApiResponse<ProgramacionDetalle> crear(@Valid @RequestBody ProgramacionSolicitud datos,@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
        permisos.exigir(jwt,"PROGRAMACION_CREAR","Administrador"); return new ApiResponse<>(service.crear(datos));
    }

    @Operation(summary="RF-13 Asignar o cambiar el entrenador") @PatchMapping("/programaciones/{id}/entrenador")
    @PreAuthorize("hasAuthority('PROGRAMACION_ASIGNAR_ENTRENADOR')")
    public ApiResponse<ProgramacionDetalle> asignarEntrenador(@PathVariable Long id,@Valid @RequestBody AsignacionEntrenador datos,@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
        permisos.exigir(jwt,"PROGRAMACION_ASIGNAR_ENTRENADOR","Administrador"); return new ApiResponse<>(service.asignarEntrenador(id,datos.idEntrenador()));
    }

    @Operation(summary="RF-33 Cancelar actividad programada",description="Cancela tambien todas sus inscripciones activas (RN-43).")
    @PatchMapping("/programaciones/{id}/cancelar")
    @PreAuthorize("hasAuthority('PROGRAMACION_CANCELAR')")
    public ApiResponse<ProgramacionCancelada> cancelar(@PathVariable Long id,@Valid @RequestBody Confirmacion datos,@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
        permisos.exigir(jwt,"PROGRAMACION_CANCELAR","Administrador"); return new ApiResponse<>(service.cancelar(id,datos));
    }

    @Operation(summary="RF-17 Consultar clientes inscritos") @GetMapping("/programaciones/{id}/inscritos")
    @PreAuthorize("hasAuthority('INSCRIPCION_CONSULTAR_PROGRAMACION')")
    public ApiResponse<InscritosProgramacion> inscritos(@PathVariable Long id,@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
        permisos.exigir(jwt,"INSCRIPCION_CONSULTAR_PROGRAMACION","Administrador","Recepcionista"); return new ApiResponse<>(service.inscritos(id));
    }

    @Operation(summary="RF-18 Consultar mi agenda de entrenador",description="El entrenador se toma del token: solo ve lo suyo (RN-25).")
    @GetMapping("/agenda")
    @PreAuthorize("hasAuthority('AGENDA_ENTRENADOR_CONSULTAR')")
    public ApiResponse<ResultadoConsulta<ProgramacionDetalle>> agenda(@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
        permisos.exigir(jwt,"AGENDA_ENTRENADOR_CONSULTAR","Entrenador"); return new ApiResponse<>(service.agenda(permisos.idUsuario(jwt)));
    }
}
