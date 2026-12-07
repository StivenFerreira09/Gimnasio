package com.gimnasio.autenticacion.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Datos que envía el usuario para restablecer su contraseña con el código
public class RestablecerContrasenaRequest {

    // Correo registrado de la cuenta
    @NotBlank
    @Email
    private String correo;

    // Código de 6 dígitos que llegó al correo
    @NotBlank
    @Pattern(regexp = "^[0-9]{6}$", message = "El código debe tener 6 dígitos")
    private String codigo;

    // Nueva contraseña: mismas reglas que al crearla
    @NotBlank
    @Size(min = 8, max = 20, message = "La contraseña debe tener entre 8 y 20 caracteres")
    private String contrasena;

    // Confirmación: debe ser igual a la contraseña
    @NotBlank
    private String confirmacion;

    // Constructor vacío
    public RestablecerContrasenaRequest() {
    }

    // Constructor con todos los campos
    public RestablecerContrasenaRequest(String correo, String codigo, String contrasena, String confirmacion) {
        this.correo = correo;
        this.codigo = codigo;
        this.contrasena = contrasena;
        this.confirmacion = confirmacion;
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