package com.gimnasio.actividades.dto;

import jakarta.validation.constraints.*;

// RF-32: datos para registrar o editar un espacio.
public record EspacioSolicitud(@NotBlank @Size(max=100) String nombre,@NotNull @Positive Integer capacidad) {}
