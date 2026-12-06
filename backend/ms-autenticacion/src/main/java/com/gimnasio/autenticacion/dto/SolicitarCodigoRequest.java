package com.gimnasio.autenticacion.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

// Dato que envía el usuario para pedir el código de recuperación
public class SolicitarCodigoRequest {

    // Correo registrado de la cuenta (RN-51)
    @NotBlank
    @Email
    private String correo;

    // Constructor vacío
    public SolicitarCodigoRequest() {
    }

    // Constructor con todos los campos
    public SolicitarCodigoRequest(String correo) {
        this.correo = correo;
    }

    // Getters y setters

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }
}