package com.gimnasio.actividades.entity;

import com.gimnasio.actividades.dto.DiaSemana;
import jakarta.persistence.*;
import java.time.LocalTime;

@Entity @Table(name="programacion")
public class Programacion {
    public enum Estado { Programada, Cancelada }

    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="id_programacion") private Long id;
    @Column(name="id_actividad",nullable=false) private Long idActividad;
    @Column(name="id_espacio",nullable=false) private Long idEspacio;
    @Column(name="id_entrenador",nullable=false) private Long idEntrenador;
    @Enumerated(EnumType.STRING) @Column(name="dia_semana",nullable=false) private DiaSemana diaSemana;
    @Column(name="hora_inicio",nullable=false) private LocalTime horaInicio;
    @Column(name="hora_fin",nullable=false) private LocalTime horaFin;
    @Enumerated(EnumType.STRING) @Column(name="estado",nullable=false) private Estado estado=Estado.Programada;

    protected Programacion() {}
    public Programacion(Long idActividad,Long idEspacio,Long idEntrenador,DiaSemana diaSemana,LocalTime horaInicio,LocalTime horaFin) {
        this.idActividad=idActividad; this.idEspacio=idEspacio; this.idEntrenador=idEntrenador;
        this.diaSemana=diaSemana; this.horaInicio=horaInicio; this.horaFin=horaFin;
    }

    public void setIdEntrenador(Long idEntrenador) { this.idEntrenador=idEntrenador; }
    public void cancelar() { this.estado=Estado.Cancelada; }

    public Long getId() { return id; }
    public Long getIdActividad() { return idActividad; }
    public Long getIdEspacio() { return idEspacio; }
    public Long getIdEntrenador() { return idEntrenador; }
    public DiaSemana getDiaSemana() { return diaSemana; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFin() { return horaFin; }
    public Estado getEstado() { return estado; }
}
