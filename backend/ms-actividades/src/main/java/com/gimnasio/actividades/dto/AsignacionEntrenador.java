package com.gimnasio.actividades.dto;

import jakarta.validation.constraints.*;

public record AsignacionEntrenador(@NotNull @Positive Long idEntrenador) {}
