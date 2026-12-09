package com.gimnasio.ms_membresias.dto;

import com.gimnasio.ms_membresias.entity.Beneficio;

public record BeneficioResponse(Long id, String nombre, String descripcion, String estado) {
    public static BeneficioResponse from(Beneficio b) {
        return new BeneficioResponse(b.getId(), b.getNombre(), b.getDescripcion(), b.getEstado().name());
    }
}
