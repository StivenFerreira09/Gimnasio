package com.gimnasio.entrenadores.dto;

import jakarta.validation.constraints.*;
public record DatosUsuario(@NotBlank @Size(max=150) String nombre,
     @NotBlank @Size(max=20) String documento,
     @NotBlank @Email @Size(max=150) String correo,
     @Size(max=10) String telefono) {}
