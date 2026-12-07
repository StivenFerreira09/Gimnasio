package com.gimnasio.autenticacion.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

// Datos que envía el usuario para verificar el código de recuperación (paso 2)
public class VerificarCodigoRequest {

    // Correo registrado de la cuenta
    @NotBlank
    @Email
    private String correo;

    // Código de 6 dígitos que llegó al correo
    @NotBlank
    @Pattern(regexp = "^[0-9]{6}$", message = "El código debe tener 6 dígitos")
    private String codigo;

    // Constructor vacío
    public VerificarCodigoRequest() {
    }

    // Constructor con todos los campos
    public VerificarCodigoRequest(String correo, String codigo) {
        this.correo = correo;
        this.codigo = codigo;
    }

    // Getters y setters

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }
}