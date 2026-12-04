package com.gimnasio.actividades.dto;

import java.time.LocalTime;

public record ProgramacionDetalle(Long idProgramacion,Long idActividad,String actividad,DiaSemana diaSemana,
        LocalTime horaInicio,LocalTime horaFin,Long idEspacio,String espacio,Long idEntrenador,String entrenador,
        String estado,Integer capacidadMaxima,Integer cupoDisponible,InfoMembresia membresia) {
    public ProgramacionDetalle conMembresia(InfoMembresia info) {
        return new ProgramacionDetalle(idProgramacion,idActividad,actividad,diaSemana,horaInicio,horaFin,idEspacio,espacio,
            idEntrenador,entrenador,estado,capacidadMaxima,cupoDisponible,info);
    }
}
