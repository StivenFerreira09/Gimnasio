package com.gimnasio.actividades.dto;

import jakarta.validation.constraints.*;

// RF-31: datos para registrar o editar una actividad del catalogo (RN-13).
public record ActividadSolicitud(@NotBlank @Size(max=100) String nombre,
        @NotBlank @Size(max=255) String descripcion,
        @NotNull @Positive Integer capacidadMaxima) {}
