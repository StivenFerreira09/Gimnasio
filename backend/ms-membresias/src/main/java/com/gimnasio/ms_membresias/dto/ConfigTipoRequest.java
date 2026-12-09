package com.gimnasio.ms_membresias.dto;

import java.util.List;
import jakarta.validation.constraints.NotNull;
import com.gimnasio.ms_membresias.entity.TipoMembresiaActividad.PeriodoLimite;

public record ConfigTipoRequest(
        List<ActividadConfig> actividades,
        List<BeneficioConfig> beneficios) {

    public record ActividadConfig(@NotNull Long actividadId, Integer limite, PeriodoLimite periodoLimite) {}
    public record BeneficioConfig(@NotNull Long beneficioId, String cantidad) {}
}
