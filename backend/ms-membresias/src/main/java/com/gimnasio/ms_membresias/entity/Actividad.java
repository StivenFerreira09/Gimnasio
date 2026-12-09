package com.gimnasio.ms_membresias.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

@Entity
@Table(name = "actividad")
@Immutable
public class Actividad {
    public enum Estado { Activa, Inactiva }

    @Id @Column(name = "id_actividad")
    private Long id;
    @Column(name = "nombre_actividad", nullable = false, length = 100)
    private String nombreActividad;
    @Column(nullable = false, length = 255)
    private String descripcion;
    @Column(name = "capacidad_maxima", nullable = false)
    private Integer capacidadMaxima;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Estado estado;

    public Long getId() { return id; }
    public String getNombreActividad() { return nombreActividad; }
    public Integer getCapacidadMaxima() { return capacidadMaxima; }
    public Estado getEstado() { return estado; }
}
