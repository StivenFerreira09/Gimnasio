package com.gimnasio.autenticacion.dto;

import java.util.List;

import com.gimnasio.autenticacion.entity.NombreRol;

// Datos de un rol con la lista de sus permisos
public class RolResponse {
    private Long idRol;
    private NombreRol nombre;
    private String descripcion;
    private List<PermisoResponse> permisos;

    // Constructor vacío
    public RolResponse() {
    }

    // Constructor con todos los campos
    public RolResponse(Long idRol, NombreRol nombre, String descripcion, List<PermisoResponse> permisos) {
        this.idRol = idRol;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.permisos = permisos;
    }

    // Getters y setters

    public Long getIdRol() {
        return idRol;
    }

    public void setIdRol(Long idRol) {
        this.idRol = idRol;
    }

    public NombreRol getNombre() {
        return nombre;
    }

    public void setNombre(NombreRol nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public List<PermisoResponse> getPermisos() {
        return permisos;
    }

    public void setPermisos(List<PermisoResponse> permisos) {
        this.permisos = permisos;
    }
}