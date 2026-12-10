package com.gimnasio.ms_membresias.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

@Entity
@Table(name = "usuario")
@Immutable
public class Usuario {
    public enum Estado { Activo, Inactivo }

    @Id @Column(name = "id_usuario")
    private Long id;
    @Column(name = "id_rol", nullable = false)
    private Long idRol;
    @Column(nullable = false, length = 150)
    private String correo;
    @Column(length = 255)
    private String contrasena;
    @Column(nullable = false, length = 150)
    private String nombre;
    @Column(nullable = false, length = 20)
    private String documento;
    @Column(length = 20)
    private String telefono;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Estado estado;

    public Long getId() { return id; }
    public String getCorreo() { return correo; }
    public String getNombre() { return nombre; }
    public Estado getEstado() { return estado; }
    public void setId(Long id) { this.id = id; }
    public void setIdRol(Long idRol) { this.idRol = idRol; }
    public void setCorreo(String correo) { this.correo = correo; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setDocumento(String documento) { this.documento = documento; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public void setEstado(Estado estado) { this.estado = estado; }
}
