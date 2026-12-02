package com.gimnasio.autenticacion.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// Entidad de la tabla usuario
// Guarda la cuenta con la que se inicia sesión
@Entity
@Table(name = "usuario")
public class Usuario {

    // Llave primaria; MySQL la genera con AUTO_INCREMENT
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long idUsuario;

    @ManyToOne // Relación muchos a uno
    @JoinColumn(name = "id_rol", nullable = false)
    private Rol rol;

    // Correo único y obligatorio
    @Column(name = "correo", length = 150, nullable = false, unique = true)
    private String correo;

    // Hash de la contraseña
    // Queda en null hasta que el usuario la crea desde el enlace
    @Column(name = "contrasena", length = 255)
    private String contrasena;

    // Nombre completo del usuario
    @Column(name = "nombre", length = 150, nullable = false)
    private String nombre;

    // Documento único entre todos los usuarios
    @Column(name = "documento", length = 20, nullable = false, unique = true)
    private String documento;

    // Teléfono opcional
    @Column(name = "telefono", length = 20)
    private String telefono;

    // Estado de la cuenta (Activo o Inactivo), guardado como texto
    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoUsuario estado;

    // Constructor vacío: lo necesita JPA para crear el objeto
    public Usuario() {
    }

    // Constructor con todos los campos
    public Usuario(Long idUsuario, Rol rol, String correo, String contrasena, String nombre,
            String documento, String telefono, EstadoUsuario estado) {
        this.idUsuario = idUsuario;
        this.rol = rol;
        this.correo = correo;
        this.contrasena = contrasena;
        this.nombre = nombre;
        this.documento = documento;
        this.telefono = telefono;
        this.estado = estado;
    }

    // Getters y setters

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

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

    public EstadoUsuario getEstado() {
        return estado;
    }

    public void setEstado(EstadoUsuario estado) {
        this.estado = estado;
    }
}