package com.gimnasio.ms_membresias.dto;

import java.time.LocalDate;
import com.gimnasio.ms_membresias.entity.Membresia;

public record MembresiaResponse(
        Long id, Long clienteId, String tipoMembresia,
        LocalDate fechaInicio, LocalDate fechaVencimiento, String estado) {
    public static MembresiaResponse from(Membresia m) {
        return new MembresiaResponse(m.getId(), m.getClienteId(),
                m.getTipoMembresia().getNombre(), m.getFechaInicio(),
                m.getFechaVencimiento(), m.getEstado().name());
    }
}