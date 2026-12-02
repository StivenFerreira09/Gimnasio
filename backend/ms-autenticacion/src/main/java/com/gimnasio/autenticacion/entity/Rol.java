package com.gimnasio.autenticacion.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

// Entidad de la tabla rol
// 4 roles fijos (Administrador, Recepcionista, Entrenador, Cliente)
@Entity
@Table(name = "rol")
public class Rol {

    // Llave primaria; MySQL la genera con AUTO_INCREMENT
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rol")
    private Long idRol;

    // Nombre del rol. EnumType.STRING lo guarda como texto ("Cliente")
    @Enumerated(EnumType.STRING)
    @Column(name = "nombre", nullable = false, unique = true)
    private NombreRol nombre;

    // Descripción opcional del rol
    @Column(name = "descripcion", length = 255)
    private String descripcion;

    @ManyToMany // Relación muchos a muchos
    @JoinTable(name = "rol_permiso", joinColumns = @JoinColumn(name = "id_rol"), inverseJoinColumns = @JoinColumn(name = "id_permiso"))
    private List<Permiso> permisos = new ArrayList<>();
    // La relación se guarda en la tabla intermedia rol_permiso:
    // joinColumns -> columna que apunta a este rol (id_rol)
    // inverseJoinColumns -> columna que apunta al permiso (id_permiso)

    // Constructor vacío: lo necesita JPA para crear el objeto
    public Rol() {
    }

    // Constructor con todos los campos
    public Rol(Long idRol, NombreRol nombre, String descripcion, List<Permiso> permisos) {
        this.idRol = idRol;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.permisos = permisos;
    }

    // Getters y setters

    public Long getIdRol() {
        return idRol;
    }

    public void setIdRol(Long idRol) {
        this.idRol = idRol;
    }

    public NombreRol getNombre() {
        return nombre;
    }

    public void setNombre(NombreRol nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public List<Permiso> getPermisos() {
        return permisos;
    }

    public void setPermisos(List<Permiso> permisos) {
        this.permisos = permisos;
    }
}