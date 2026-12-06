package com.gimnasio.actividades.dto;

import jakarta.validation.constraints.*;
import java.time.LocalTime;

// RF-12: una programacion tiene actividad, dia, horario, espacio y entrenador (RN-13).
public record ProgramacionSolicitud(@NotNull @Positive Long idActividad,
        @NotNull @Positive Long idEspacio,
        @NotNull @Positive Long idEntrenador,
        @NotNull DiaSemana diaSemana,
        @NotNull LocalTime horaInicio,
        @NotNull LocalTime horaFin) {}
