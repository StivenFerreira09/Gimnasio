package com.gimnasio.actividades.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity @Table(name="inscripcion")
public class Inscripcion {
    public enum Estado { Activa, Cancelada }

    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="id_inscripcion") private Long id;
    @Column(name="id_cliente",nullable=false) private Long idCliente;
    @Column(name="id_programacion",nullable=false) private Long idProgramacion;
    @Column(name="fecha_inscripcion",nullable=false) private LocalDate fechaInscripcion;
    @Enumerated(EnumType.STRING) @Column(name="estado",nullable=false) private Estado estado=Estado.Activa;

    protected Inscripcion() {}
    public Inscripcion(Long idCliente,Long idProgramacion,LocalDate fechaInscripcion) {
        this.idCliente=idCliente; this.idProgramacion=idProgramacion; this.fechaInscripcion=fechaInscripcion;
    }

    public void cancelar() { this.estado=Estado.Cancelada; }

    public Long getId() { return id; }
    public Long getIdCliente() { return idCliente; }
    public Long getIdProgramacion() { return idProgramacion; }
    public LocalDate getFechaInscripcion() { return fechaInscripcion; }
    public Estado getEstado() { return estado; }
}
