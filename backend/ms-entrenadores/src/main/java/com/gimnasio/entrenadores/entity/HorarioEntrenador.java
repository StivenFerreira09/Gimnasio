package com.gimnasio.entrenadores.entity;

import com.gimnasio.entrenadores.dto.DiaSemana;
import jakarta.persistence.*;
import java.time.LocalTime;
@Entity @Table(name="horario_entrenador")
public class HorarioEntrenador {
     @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="id_horario_entrenador") private Long id;
     @Column(name="id_entrenador",nullable=false) private Long idEntrenador;
     @Enumerated(EnumType.STRING) @Column(name="dia_semana",nullable=false) private DiaSemana diaSemana;
     @Column(name="hora_inicio",nullable=false) private LocalTime horaInicio;
     @Column(name="hora_fin",nullable=false) private LocalTime horaFin;
     protected HorarioEntrenador() {}
     public HorarioEntrenador(Long idEntrenador,DiaSemana diaSemana,LocalTime horaInicio,LocalTime horaFin) { this.idEntrenador=idEntrenador; this.diaSemana=diaSemana;this.horaInicio=horaInicio;this.horaFin=horaFin; }
     public Long getId(){return id;} public DiaSemana getDiaSemana(){return diaSemana;} public LocalTime getHoraInicio(){return horaInicio;} public LocalTime getHoraFin(){return horaFin;}
}
