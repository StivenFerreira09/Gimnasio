package com.gimnasio.ms_membresias.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.gimnasio.ms_membresias.dto.MembresiaRequest;
import com.gimnasio.ms_membresias.dto.MembresiaResponse;
import com.gimnasio.ms_membresias.service.MembresiaService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/membresias")
public class MembresiaController {

    private final MembresiaService service;

    public MembresiaController(MembresiaService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('MEMBRESIA_ASIGNAR')")
    public MembresiaResponse asignar(@Valid @RequestBody MembresiaRequest request) {
        return service.asignar(request);
    }

    @PostMapping("/renovar")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('MEMBRESIA_RENOVAR')")
    public MembresiaResponse renovar(@Valid @RequestBody MembresiaRequest request) {
        return service.renovar(request);
    }

    @GetMapping("/cliente/{clienteId}")
    @PreAuthorize("hasAuthority('MEMBRESIA_CONSULTAR_CLIENTE')")
    public List<MembresiaResponse> porCliente(@PathVariable Long clienteId,
                                              @AuthenticationPrincipal Jwt jwt) {
        return service.listarPorCliente(clienteId, jwt);
    }

    @GetMapping("/estado")
    @PreAuthorize("hasAuthority('MEMBRESIA_CONSULTAR_ESTADO')")
    public List<MembresiaResponse> porEstado(
            @RequestParam(defaultValue = "Activas") MembresiaService.FiltroConsulta filtro) {
        return service.consultarEstado(filtro);
    }
}