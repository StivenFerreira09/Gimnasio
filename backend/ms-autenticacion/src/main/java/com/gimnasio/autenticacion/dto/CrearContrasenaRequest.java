package com.gimnasio.autenticacion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Datos que envía el usuario al crear su contraseña desde el enlace
public class CrearContrasenaRequest {

    // Token que venía en el enlace del correo
    @NotBlank
    private String token;

    // Nueva contraseña
    @NotBlank
    @Size(min = 8, max = 20, message = "La contraseña debe tener entre 8 y 20 caracteres")
    private String contrasena;

    // Confirmación: debe ser igual a la contraseña
    @NotBlank
    private String confirmacion;

    // Constructor vacío: lo usa Spring para convertir el JSON en este objeto
    public CrearContrasenaRequest() {
    }

    // Constructor con todos los campos
    public CrearContrasenaRequest(String token, String contrasena, String confirmacion) {
        this.token = token;
        this.contrasena = contrasena;
        this.confirmacion = confirmacion;
    }

    // Getters y setters

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public String getConfirmacion() {
        return confirmacion;
    }

    public void setConfirmacion(String confirmacion) {
        this.confirmacion = confirmacion;
    }
}