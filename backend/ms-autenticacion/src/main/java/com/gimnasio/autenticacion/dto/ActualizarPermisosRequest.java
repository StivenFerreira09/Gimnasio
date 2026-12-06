package com.gimnasio.autenticacion.dto;

import java.util.List;

import jakarta.validation.constraints.NotNull;

// Lista de permisos que tendrá el rol. Reemplaza los que tenía antes
public class ActualizarPermisosRequest {

    // Ids de los permisos (ej: [1, 2, 5]). Puede venir vacía, pero no null
    @NotNull
    private List<Long> idsPermisos;

    // Constructor vacío
    public ActualizarPermisosRequest() {
    }

    // Constructor con todos los campos
    public ActualizarPermisosRequest(List<Long> idsPermisos) {
        this.idsPermisos = idsPermisos;
    }

    // Getters y setters

    public List<Long> getIdsPermisos() {
        return idsPermisos;
    }

    public void setIdsPermisos(List<Long> idsPermisos) {
        this.idsPermisos = idsPermisos;
    }
}