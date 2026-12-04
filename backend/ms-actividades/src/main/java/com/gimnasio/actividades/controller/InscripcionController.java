package com.gimnasio.actividades.controller;

import com.gimnasio.actividades.dto.*;
import com.gimnasio.actividades.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

// El cliente se toma del token (sub): nadie puede inscribir ni cancelar por otro (RN-19, RN-36).
@RestController @Tag(name="Inscripciones")
public class InscripcionController {
    private final InscripcionService service; private final Permisos permisos;
    public InscripcionController(InscripcionService service,Permisos permisos) { this.service=service; this.permisos=permisos; }

    @Operation(summary="RF-15 Inscribirse en una actividad programada") @PostMapping("/programaciones/{id}/inscripciones")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('INSCRIPCION_CREAR')")
    public ApiResponse<InscripcionRespuesta> inscribir(@PathVariable Long id,@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
        permisos.exigir(jwt,"INSCRIPCION_CREAR","Cliente"); return new ApiResponse<>(service.inscribir(permisos.idUsuario(jwt),id));
    }

    @Operation(summary="RF-16 Cancelar mi inscripcion") @PatchMapping("/inscripciones/{id}/cancelar")
    @PreAuthorize("hasAuthority('INSCRIPCION_CANCELAR')")
    public ApiResponse<InscripcionRespuesta> cancelar(@PathVariable Long id,@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
        permisos.exigir(jwt,"INSCRIPCION_CANCELAR","Cliente"); return new ApiResponse<>(service.cancelar(permisos.idUsuario(jwt),id));
    }

    @Operation(summary="RF-19 Consultar mis inscripciones") @GetMapping("/inscripciones/mias")
    @PreAuthorize("hasAuthority('INSCRIPCION_CONSULTAR_PROPIAS')")
    public ApiResponse<ResultadoConsulta<InscripcionRespuesta>> mias(@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
        permisos.exigir(jwt,"INSCRIPCION_CONSULTAR_PROPIAS","Cliente"); return new ApiResponse<>(service.mias(permisos.idUsuario(jwt)));
    }
}
