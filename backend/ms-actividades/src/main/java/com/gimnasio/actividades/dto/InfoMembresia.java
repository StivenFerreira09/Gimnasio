package com.gimnasio.actividades.dto;

// RF-14 y RN-41: solo se llena cuando quien consulta es un Cliente.
// limite y restantes quedan en null cuando el plan no limita la actividad.
public record InfoMembresia(boolean incluida,Integer limite,String periodoLimite,Integer restantes,String mensaje) {}
