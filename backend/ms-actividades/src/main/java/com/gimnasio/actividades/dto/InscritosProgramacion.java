package com.gimnasio.actividades.dto;

import java.util.List;

// RF-17: nombres de los inscritos y total de cupos ocupados.
public record InscritosProgramacion(Long idProgramacion,Integer capacidadMaxima,int totalInscritos,List<Inscrito> inscritos) {}
