package com.gimnasio.ms_membresias.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.gimnasio.ms_membresias.dto.ApiResponse;
import com.gimnasio.ms_membresias.dto.ConfigTipoRequest;
import com.gimnasio.ms_membresias.dto.TipoMembresiaRequest;
import com.gimnasio.ms_membresias.dto.TipoMembresiaResponse;
import com.gimnasio.ms_membresias.service.CatalogoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/tipos-membresia")
public class TipoMembresiaController {
    private final CatalogoService service;
    public TipoMembresiaController(CatalogoService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('TIPO_MEMBRESIA_CREAR')")
    public ApiResponse<TipoMembresiaResponse> crear(@Valid @RequestBody TipoMembresiaRequest r) {
        return new ApiResponse<>(service.crearTipo(r));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('TIPO_MEMBRESIA_CONSULTAR')")
    public ApiResponse<List<TipoMembresiaResponse>> listar() {
        return new ApiResponse<>(service.listarTipos());
    }

    @PutMapping("/{id}/configuracion")
    @PreAuthorize("hasAuthority('TIPO_MEMBRESIA_CONFIGURAR')")
    public ApiResponse<TipoMembresiaResponse> configurar(@PathVariable Long id,
                                                         @Valid @RequestBody ConfigTipoRequest r) {
        return new ApiResponse<>(service.configurarTipo(id, r));
    }
}
