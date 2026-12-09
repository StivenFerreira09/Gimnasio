package com.gimnasio.ms_membresias.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import com.gimnasio.ms_membresias.entity.TipoMembresia.UnidadDuracion;

public record TipoMembresiaRequest(
        @NotBlank String nombre,
        @NotNull @DecimalMin("0.00") BigDecimal precio,
        @NotNull @Positive Integer duracion,
        @NotNull UnidadDuracion unidadDuracion) {}
