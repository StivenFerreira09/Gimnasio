package com.gimnasio.ms_membresias.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import com.gimnasio.ms_membresias.dto.ApiResponse;
import com.gimnasio.ms_membresias.dto.MembresiaRequest;
import com.gimnasio.ms_membresias.dto.MembresiaResponse;
import com.gimnasio.ms_membresias.service.MembresiaService;
import jakarta.validation.Valid;

@RestController
public class MembresiaController {
    private final MembresiaService service;
    public MembresiaController(MembresiaService service) { this.service = service; }

    @PostMapping({"", "/"})
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('MEMBRESIA_ASIGNAR')")
    public ApiResponse<MembresiaResponse> asignar(@Valid @RequestBody MembresiaRequest r) {
        return new ApiResponse<>(service.asignar(r));
    }

    @PostMapping("/renovar")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('MEMBRESIA_RENOVAR')")
    public ApiResponse<MembresiaResponse> renovar(@Valid @RequestBody MembresiaRequest r) {
        return new ApiResponse<>(service.renovar(r));
    }

    @GetMapping("/cliente/{clienteId}")
    @PreAuthorize("hasAuthority('MEMBRESIA_CONSULTAR_CLIENTE')")
    public ApiResponse<List<MembresiaResponse>> porCliente(@PathVariable Long clienteId,
                                                           @AuthenticationPrincipal Jwt jwt) {
        return new ApiResponse<>(service.listarPorCliente(clienteId, jwt));
    }

    @GetMapping("/estado")
    @PreAuthorize("hasAuthority('MEMBRESIA_CONSULTAR_ESTADO')")
    public ApiResponse<List<MembresiaResponse>> porEstado(
            @RequestParam(defaultValue = "Activas") MembresiaService.FiltroConsulta filtro) {
        return new ApiResponse<>(service.consultarEstado(filtro));
    }
}
