package com.gimnasio.autenticacion.dto;

import com.gimnasio.autenticacion.entity.NombreRol;

import jakarta.validation.constraints.NotNull;

// Nuevo rol que se le asigna a un usuario
public class CambiarRolRequest {

    // Obligatorio: Administrador, Recepcionista, Entrenador o Cliente
    @NotNull
    private NombreRol rol;

    // Constructor vacío
    public CambiarRolRequest() {
    }

    // Constructor con todos los campos
    public CambiarRolRequest(NombreRol rol) {
        this.rol = rol;
    }

    // Getters y setters

    public NombreRol getRol() {
        return rol;
    }

    public void setRol(NombreRol rol) {
        this.rol = rol;
    }
}