package com.gimnasio.ms_membresias.dto;

import java.math.BigDecimal;
import com.gimnasio.ms_membresias.entity.TipoMembresia;

public record TipoMembresiaResponse(
        Long id, String nombre, BigDecimal precio, Integer duracion, String unidadDuracion) {
    public static TipoMembresiaResponse from(TipoMembresia t) {
        return new TipoMembresiaResponse(t.getId(), t.getNombre(), t.getPrecio(),
                t.getDuracion(), t.getUnidadDuracion().name());
    }
}