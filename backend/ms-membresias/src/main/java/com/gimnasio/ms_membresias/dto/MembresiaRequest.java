package com.gimnasio.ms_membresias.dto;

import java.time.LocalDate;
import jakarta.validation.constraints.NotNull;

public record MembresiaRequest(
        @NotNull Long clienteId,
        @NotNull Long tipoMembresiaId,
        LocalDate fechaInicio) {}