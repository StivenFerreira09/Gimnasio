package com.gimnasio.panelcontrol.dto;

import java.time.LocalDate;

// RF-24 / CA-24. membresiasProximasAVencer es un subconjunto de membresiasActivas.
// Si una categoria no tiene datos se devuelve 0, nunca un error (RN-29).
public record Indicadores(LocalDate fechaCorte,int diasAvisoVencimiento,long clientesActivos,long membresiasActivas,
        long membresiasVencidas,long membresiasProximasAVencer,long actividadesProgramadas) {}
