package com.gimnasio.panelcontrol.dto;

import jakarta.validation.constraints.*;

// RF-36 / RN-54: entero mayor o igual a 1; el cero se rechaza.
public record ConfiguracionAviso(@NotNull @Min(value=1,message="Los dias de aviso deben ser 1 o mas") Integer diasAvisoVencimiento) {}
