package com.gimnasio.autenticacion.dto;

import com.gimnasio.autenticacion.entity.EstadoUsuario;
import com.gimnasio.autenticacion.entity.NombreRol;

// Datos de un usuario que se devuelven en las respuestas
public class UsuarioResponse {
    private Long idUsuario;
    private String nombre;
    private String documento;
    private String correo;
    private String telefono;
    private NombreRol rol;
    private EstadoUsuario estado;

    // Constructor vacío
    public UsuarioResponse() {
    }

    // Constructor con todos los campos
    public UsuarioResponse(Long idUsuario, String nombre, String documento, String correo, String telefono,
            NombreRol rol, EstadoUsuario estado) {
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.documento = documento;
        this.correo = correo;
        this.telefono = telefono;
        this.rol = rol;
        this.estado = estado;
    }

    // Getters y setters

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public NombreRol getRol() {
        return rol;
    }

    public void setRol(NombreRol rol) {
        this.rol = rol;
    }

    public EstadoUsuario getEstado() {
        return estado;
    }

    public void setEstado(EstadoUsuario estado) {
        this.estado = estado;
    }
}