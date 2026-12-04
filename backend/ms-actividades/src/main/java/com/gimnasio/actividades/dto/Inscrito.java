package com.gimnasio.actividades.dto;

import java.time.LocalDate;

public record Inscrito(Long idInscripcion,Long idCliente,String nombre,String documento,LocalDate fechaInscripcion) {}
