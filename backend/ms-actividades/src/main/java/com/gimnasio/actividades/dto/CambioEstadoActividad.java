package com.gimnasio.actividades.dto;

import com.gimnasio.actividades.entity.Actividad;
import jakarta.validation.constraints.*;

public record CambioEstadoActividad(@NotNull Actividad.Estado estado,@NotNull @AssertTrue Boolean confirmado) {}
