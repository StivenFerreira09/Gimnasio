package com.gimnasio.panelcontrol.controller;

import com.gimnasio.panelcontrol.dto.*;
import com.gimnasio.panelcontrol.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

// RN-26: el panel y su configuracion son solo para el Administrador.
@RestController @Tag(name="Panel de control")
public class PanelController {
    private final PanelService service; private final Permisos permisos;
    public PanelController(PanelService service,Permisos permisos) { this.service=service; this.permisos=permisos; }

    @Operation(summary="RF-24 Consultar indicadores del panel") @GetMapping("/indicadores")
    @PreAuthorize("hasAuthority('DASHBOARD_CONSULTAR')")
    public ApiResponse<Indicadores> indicadores(@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
        permisos.exigir(jwt,"DASHBOARD_CONSULTAR","Administrador"); return new ApiResponse<>(service.indicadores());
    }

    @Operation(summary="RF-36 Consultar dias de aviso de vencimiento") @GetMapping("/configuracion")
    @PreAuthorize("hasAuthority('CONFIGURACION_AVISO_VENCIMIENTO')")
    public ApiResponse<ConfiguracionAviso> configuracion(@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
        permisos.exigir(jwt,"CONFIGURACION_AVISO_VENCIMIENTO","Administrador"); return new ApiResponse<>(service.consultarConfiguracion());
    }

    @Operation(summary="RF-36 Configurar dias de aviso de vencimiento") @PutMapping("/configuracion")
    @PreAuthorize("hasAuthority('CONFIGURACION_AVISO_VENCIMIENTO')")
    public ApiResponse<ConfiguracionAviso> configurar(@Valid @RequestBody ConfiguracionAviso datos,@Parameter(hidden=true) @AuthenticationPrincipal Jwt jwt) {
        permisos.exigir(jwt,"CONFIGURACION_AVISO_VENCIMIENTO","Administrador"); return new ApiResponse<>(service.configurar(datos));
    }
}
