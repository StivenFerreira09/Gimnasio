package com.gimnasio.actividades.entity;

import jakarta.persistence.*;

@Entity @Table(name="actividad")
public class Actividad {
    public enum Estado { Activa, Inactiva }

    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="id_actividad") private Long id;
    @Column(name="nombre_actividad",nullable=false,length=100) private String nombre;
    @Column(name="descripcion",nullable=false,length=255) private String descripcion;
    @Column(name="capacidad_maxima",nullable=false) private Integer capacidadMaxima;
    @Enumerated(EnumType.STRING) @Column(name="estado",nullable=false) private Estado estado=Estado.Activa;

    protected Actividad() {}
    public Actividad(String nombre,String descripcion,Integer capacidadMaxima) { actualizar(nombre,descripcion,capacidadMaxima); }

    public void actualizar(String nombre,String descripcion,Integer capacidadMaxima) {
        this.nombre=nombre; this.descripcion=descripcion; this.capacidadMaxima=capacidadMaxima;
    }
    public void setEstado(Estado estado) { this.estado=estado; }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public Integer getCapacidadMaxima() { return capacidadMaxima; }
    public Estado getEstado() { return estado; }
}
