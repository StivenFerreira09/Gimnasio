package com.gimnasio.autenticacion.dto;

// Datos de un permiso que se devuelven en las respuestas
public class PermisoResponse {
    private Long idPermiso;
    private String nombre;
    private String descripcion;

    // Constructor vacío
    public PermisoResponse() {
    }

    // Constructor con todos los campos
    public PermisoResponse(Long idPermiso, String nombre, String descripcion) {
        this.idPermiso = idPermiso;
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    // Getters y setters

    public Long getIdPermiso() {
        return idPermiso;
    }

    public void setIdPermiso(Long idPermiso) {
        this.idPermiso = idPermiso;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}