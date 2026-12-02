package com.gimnasio.autenticacion.dto;

import com.gimnasio.autenticacion.entity.NombreRol;

// Datos que se devuelven al crear un usuario
public class UsuarioCreadoResponse {
    private Long idUsuario;
    private String correo;
    private NombreRol rol;

    // Constructor vacío
    public UsuarioCreadoResponse() {
    }

    // Constructor con todos los campos
    public UsuarioCreadoResponse(Long idUsuario, String correo, NombreRol rol) {
        this.idUsuario = idUsuario;
        this.correo = correo;
        this.rol = rol;
    }

    // Getters y setters

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public NombreRol getRol() {
        return rol;
    }

    public void setRol(NombreRol rol) {
        this.rol = rol;
    }
}