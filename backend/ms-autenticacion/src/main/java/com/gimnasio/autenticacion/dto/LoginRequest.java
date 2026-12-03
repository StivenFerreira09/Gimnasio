package com.gimnasio.autenticacion.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

// Datos que envía el usuario para iniciar sesión
public class LoginRequest {

    // Correo
    @NotBlank
    @Email
    private String correo;

    @NotBlank
    private String contrasena;

    // Constructor vacío: lo usa Spring para convertir el JSON en este objeto
    public LoginRequest() {
    }

    // Constructor con todos los campos
    public LoginRequest(String correo, String contrasena) {
        this.correo = correo;
        this.contrasena = contrasena;
    }

    // Getters y setters

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }
}