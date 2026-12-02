package com.gimnasio.autenticacion.dto;

import com.gimnasio.autenticacion.entity.NombreRol;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Datos que llegan para crear un usuario
public class CrearUsuarioRequest {

        // Obligatorio, con formato de correo
        @NotBlank
        @Email
        @Size(max = 150)
        private String correo;

        // Obligatorio
        @NotBlank
        @Size(max = 150)
        private String nombre;

        // Obligatorio
        @NotBlank
        @Size(max = 20)
        private String documento;

        // Opcional
        @Size(max = 10)
        private String telefono;

        // Obligatorio
        @NotNull
        private NombreRol rol;

        // Constructor vacío: lo usa Spring para convertir el JSON en este objeto
        public CrearUsuarioRequest() {
        }

        // Constructor con todos los campos
        public CrearUsuarioRequest(String correo, String nombre, String documento, String telefono, NombreRol rol) {
                this.correo = correo;
                this.nombre = nombre;
                this.documento = documento;
                this.telefono = telefono;
                this.rol = rol;
        }

        // Getters y setters

        public String getCorreo() {
                return correo;
        }

        public void setCorreo(String correo) {
                this.correo = correo;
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
}