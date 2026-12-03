package com.gimnasio.autenticacion.dto;

import com.gimnasio.autenticacion.entity.EstadoUsuario;

import jakarta.validation.constraints.NotNull;

// Dato que llega para activar o desactivar un usuario
public class CambiarEstadoRequest {

    // Obligatorio: Activo o Inactivo
    @NotNull
    private EstadoUsuario estado;

    // Constructor vacío
    public CambiarEstadoRequest() {
    }

    // Constructor con todos los campos
    public CambiarEstadoRequest(EstadoUsuario estado) {
        this.estado = estado;
    }

    // Getters y setters

    public EstadoUsuario getEstado() {
        return estado;
    }

    public void setEstado(EstadoUsuario estado) {
        this.estado = estado;
    }
}