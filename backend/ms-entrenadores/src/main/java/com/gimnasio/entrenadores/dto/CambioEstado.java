package com.gimnasio.entrenadores.dto;

import jakarta.validation.constraints.*;
public record CambioEstado(@NotNull Estado estado,@NotNull @AssertTrue Boolean confirmado) {
     public enum Estado { Activo, Inactivo }
}
