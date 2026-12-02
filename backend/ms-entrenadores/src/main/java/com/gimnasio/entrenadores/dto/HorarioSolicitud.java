package com.gimnasio.entrenadores.dto;

import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
public record HorarioSolicitud(@NotEmpty List<@NotNull @Valid BloqueHorario> bloques) {}
