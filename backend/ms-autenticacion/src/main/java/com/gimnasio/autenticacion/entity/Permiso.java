package com.gimnasio.autenticacion.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Entidad de la tabla permiso
// Cada permiso es una acción del sistema
@Entity
@Table(name = "permiso")
public class Permiso {

    // Llave primaria; MySQL la genera con AUTO_INCREMENT
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_permiso")
    private Long idPermiso;

    // Nombre único del permiso; es el que viajará en el JWT
    @Column(name = "nombre", length = 100, nullable = false, unique = true)
    private String nombre;

    // Descripción opcional del permiso
    @Column(name = "descripcion", length = 255)
    private String descripcion;

    // Constructor vacío: lo necesita JPA para crear el objeto
    public Permiso() {
    }

    // Constructor con todos los campos
    public Permiso(Long idPermiso, String nombre, String descripcion) {
        this.idPermiso = idPermiso;
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    // Getters y setters

    public Long getIdPermiso() {
        return idPermiso;
    }

    public void setIdPermiso(Long idPermiso) {
        this.idPermiso = idPermiso;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}