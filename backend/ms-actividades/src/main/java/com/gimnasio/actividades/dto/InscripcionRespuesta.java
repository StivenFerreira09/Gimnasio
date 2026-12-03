package com.gimnasio.actividades.dto;

import java.time.LocalDate;

// restantes: inscripciones que le quedan al cliente en el periodo (RN-41); null si no hay limite.
public record InscripcionRespuesta(Long idInscripcion,LocalDate fechaInscripcion,String estado,
        ProgramacionDetalle programacion,Integer restantes) {}
