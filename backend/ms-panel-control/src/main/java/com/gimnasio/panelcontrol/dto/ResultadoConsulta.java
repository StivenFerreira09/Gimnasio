package com.gimnasio.panelcontrol.dto;

import java.util.List;
public record ResultadoConsulta<T>(List<T> resultados,String mensaje) {}
