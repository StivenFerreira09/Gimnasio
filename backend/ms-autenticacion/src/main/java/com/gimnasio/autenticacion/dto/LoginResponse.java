package com.gimnasio.autenticacion.dto;

import java.util.List;

import com.gimnasio.autenticacion.entity.NombreRol;

// Respuesta del inicio de sesión: el token y los datos que el frontend necesita
// para mostrar solo las funciones permitidas
public class LoginResponse {
    private String token; // JWT que se envía en cada petición
    private String tipo; // siempre "Bearer": va antes del token en el encabezado Authorization
    private long expiraEnSegundos; // cuánto dura el token
    private Long idUsuario;
    private String nombre;
    private NombreRol rol;
    private List<String> permisos;

    // Constructor vacío
    public LoginResponse() {
    }

    // Constructor con todos los campos
    public LoginResponse(String token, String tipo, long expiraEnSegundos, Long idUsuario, String nombre,
            NombreRol rol, List<String> permisos) {
        this.token = token;
        this.tipo = tipo;
        this.expiraEnSegundos = expiraEnSegundos;
        this.idUsuario = idUsuario;
        this.nombre = nombre;
        this.rol = rol;
        this.permisos = permisos;
    }

    // Getters y setters

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public long getExpiraEnSegundos() {
        return expiraEnSegundos;
    }

    public void setExpiraEnSegundos(long expiraEnSegundos) {
        this.expiraEnSegundos = expiraEnSegundos;
    }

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

    public NombreRol getRol() {
        return rol;
    }

    public void setRol(NombreRol rol) {
        this.rol = rol;
    }

    public List<String> getPermisos() {
        return permisos;
    }

    public void setPermisos(List<String> permisos) {
        this.permisos = permisos;
    }
}