package com.gimnasio.autenticacion.dto;

import com.gimnasio.autenticacion.entity.NombreRol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// agrupa datos inmutables de forma concisa y evita código repetitivo
public record CrearUsuarioRequest(

        @NotBlank @Email @Size(max = 150) String correo,

        @NotBlank @Size(max = 150) String nombre,

        @NotBlank @Size(max = 20) String documento,

        @Size(max = 10) String telefono,

        @NotNull NombreRol rol) {
}