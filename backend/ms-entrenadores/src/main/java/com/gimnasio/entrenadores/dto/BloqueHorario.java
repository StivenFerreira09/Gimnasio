package com.gimnasio.entrenadores.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;
public record BloqueHorario(@NotNull DiaSemana diaSemana,@NotNull LocalTime horaInicio,@NotNull LocalTime horaFin) {}
