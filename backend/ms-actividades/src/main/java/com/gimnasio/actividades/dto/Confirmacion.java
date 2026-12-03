package com.gimnasio.actividades.dto;

import jakarta.validation.constraints.*;

public record Confirmacion(@NotNull @AssertTrue Boolean confirmado) {}
