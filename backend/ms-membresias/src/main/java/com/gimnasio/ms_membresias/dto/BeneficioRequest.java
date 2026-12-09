package com.gimnasio.ms_membresias.dto;

import jakarta.validation.constraints.NotBlank;

public record BeneficioRequest(@NotBlank String nombre, String descripcion) {}
