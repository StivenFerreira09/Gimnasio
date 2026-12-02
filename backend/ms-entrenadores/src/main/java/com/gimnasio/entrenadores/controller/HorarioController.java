package com.gimnasio.entrenadores.controller;

import com.gimnasio.entrenadores.dto.*;
import com.gimnasio.entrenadores.service.*;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
@RestController @RequestMapping("/{id}/horario") @Tag(name="Horarios")
public class HorarioController {
     private final HorarioService service; private final Permisos permisos;
     public HorarioController(HorarioService service,Permisos permisos){this.service=service;this.permisos=permisos;}
     @Operation(summary="RF-34 Consultar horario fijo") @GetMapping
     @PreAuthorize("hasAnyAuthority('AGENDA_ENTRENADOR_CONSULTAR','ENTRENADOR_CONSULTAR')")
     public ApiResponse<List<BloqueHorario>> consultar(@PathVariable Long id,@io.swagger.v3.oas.annotations.Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt){
         if(permisos.esRol(jwt,"Entrenador")) {
             permisos.exigir(jwt,"AGENDA_ENTRENADOR_CONSULTAR","Entrenador");
             if(!permisos.esPropio(jwt,id)) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Solo puede consultar su propio horario");
         } else permisos.exigir(jwt,"ENTRENADOR_CONSULTAR","Administrador","Recepcionista");
         return new ApiResponse<>(service.consultar(id));
     }
     @Operation(summary="RF-34 Definir horario fijo completo") @PutMapping
     @PreAuthorize("hasAuthority('HORARIO_ENTRENADOR_DEFINIR')")
     public ApiResponse<List<BloqueHorario>> definir(@PathVariable Long id,@Valid @RequestBody HorarioSolicitud datos,@io.swagger.v3.oas.annotations.Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt){
         permisos.exigir(jwt,"HORARIO_ENTRENADOR_DEFINIR","Administrador","Recepcionista"); return new ApiResponse<>(service.definir(id,datos));
     }
}
