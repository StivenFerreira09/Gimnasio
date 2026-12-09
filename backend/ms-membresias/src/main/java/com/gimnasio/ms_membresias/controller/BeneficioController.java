package com.gimnasio.ms_membresias.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.gimnasio.ms_membresias.dto.ApiResponse;
import com.gimnasio.ms_membresias.dto.BeneficioRequest;
import com.gimnasio.ms_membresias.dto.BeneficioResponse;
import com.gimnasio.ms_membresias.entity.Beneficio;
import com.gimnasio.ms_membresias.service.CatalogoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/beneficios")
public class BeneficioController {
    private final CatalogoService service;
    public BeneficioController(CatalogoService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('BENEFICIO_GESTIONAR')")
    public ApiResponse<BeneficioResponse> crear(@Valid @RequestBody BeneficioRequest r) {
        return new ApiResponse<>(service.crearBeneficio(r));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('BENEFICIO_GESTIONAR')")
    public ApiResponse<List<BeneficioResponse>> listar() {
        return new ApiResponse<>(service.listarBeneficios());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('BENEFICIO_GESTIONAR')")
    public ApiResponse<BeneficioResponse> actualizar(@PathVariable Long id,
                                                     @Valid @RequestBody BeneficioRequest r) {
        return new ApiResponse<>(service.actualizarBeneficio(id, r));
    }

    @PutMapping("/{id}/estado")
    @PreAuthorize("hasAuthority('BENEFICIO_GESTIONAR')")
    public ApiResponse<BeneficioResponse> cambiarEstado(@PathVariable Long id,
                                                        @RequestParam Beneficio.Estado estado) {
        return new ApiResponse<>(service.cambiarEstadoBeneficio(id, estado));
    }
}
