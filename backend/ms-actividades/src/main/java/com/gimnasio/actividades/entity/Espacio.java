package com.gimnasio.actividades.entity;

import jakarta.persistence.*;

@Entity @Table(name="espacio")
public class Espacio {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="id_espacio") private Long id;
    @Column(name="nombre",nullable=false,length=100) private String nombre;
    @Column(name="capacidad",nullable=false) private Integer capacidad;

    protected Espacio() {}
    public Espacio(String nombre,Integer capacidad) { actualizar(nombre,capacidad); }

    public void actualizar(String nombre,Integer capacidad) { this.nombre=nombre; this.capacidad=capacidad; }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public Integer getCapacidad() { return capacidad; }
}
