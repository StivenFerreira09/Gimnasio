package com.gimnasio.ms_notificaciones.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CodigoRecuperacionRequest(
        @NotBlank @Email String correo,
        @NotBlank String codigo) {}