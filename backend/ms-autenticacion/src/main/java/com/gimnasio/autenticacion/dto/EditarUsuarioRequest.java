package com.gimnasio.autenticacion.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Datos que llegan para editar un usuario
public class EditarUsuarioRequest {

    // Obligatorio
    @NotBlank
    @Size(max = 150)
    private String nombre;

    // Obligatorio
    @NotBlank
    @Size(max = 20)
    private String documento;

    // Obligatorio, con formato de correo
    @NotBlank
    @Email
    @Size(max = 150)
    private String correo;

    // Opcional
    @Size(max = 10)
    private String telefono;

    // Constructor vacío: lo usa Spring para convertir el JSON en este objeto
    public EditarUsuarioRequest() {
    }

    // Constructor con todos los campos
    public EditarUsuarioRequest(String nombre, String documento, String correo, String telefono) {
        this.nombre = nombre;
        this.documento = documento;
        this.correo = correo;
        this.telefono = telefono;
    }

    // Getters y setters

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
}