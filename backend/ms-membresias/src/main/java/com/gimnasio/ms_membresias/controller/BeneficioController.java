package com.gimnasio.ms_membresias.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.gimnasio.ms_membresias.dto.BeneficioRequest;
import com.gimnasio.ms_membresias.dto.BeneficioResponse;
import com.gimnasio.ms_membresias.entity.Beneficio;
import com.gimnasio.ms_membresias.service.CatalogoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/beneficios")
public class BeneficioController {

    private final CatalogoService service;

    public BeneficioController(CatalogoService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('BENEFICIO_GESTIONAR')")
    public BeneficioResponse crear(@Valid @RequestBody BeneficioRequest request) {
        return service.crearBeneficio(request);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('BENEFICIO_GESTIONAR')")
    public List<BeneficioResponse> listar() {
        return service.listarBeneficios();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('BENEFICIO_GESTIONAR')")
    public BeneficioResponse actualizar(@PathVariable Long id,
                                        @Valid @RequestBody BeneficioRequest request) {
        return service.actualizarBeneficio(id, request);
    }

    @PutMapping("/{id}/estado")
    @PreAuthorize("hasAuthority('BENEFICIO_GESTIONAR')")
    public BeneficioResponse cambiarEstado(@PathVariable Long id,
                                           @RequestParam Beneficio.Estado estado) {
        return service.cambiarEstadoBeneficio(id, estado);
    }
}