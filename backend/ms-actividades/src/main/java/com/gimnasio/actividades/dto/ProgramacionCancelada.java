package com.gimnasio.actividades.dto;

// RF-33: la programacion cancelada y cuantas inscripciones activas se cancelaron con ella (RN-43).
public record ProgramacionCancelada(ProgramacionDetalle programacion,int inscripcionesCanceladas) {}
