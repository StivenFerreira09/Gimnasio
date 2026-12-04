package com.gimnasio.panelcontrol.entity;

import jakarta.persistence.*;

// Tabla de una sola fila (id_configuracion = 1, CHECK chk_configuracion_unica).
@Entity @Table(name="configuracion")
public class Configuracion {
    public static final long ID_UNICO=1L;

    @Id @Column(name="id_configuracion") private Long id;
    @Column(name="dias_aviso_vencimiento",nullable=false) private Integer diasAvisoVencimiento;

    protected Configuracion() {}
    public Configuracion(Integer diasAvisoVencimiento) { this.id=ID_UNICO; this.diasAvisoVencimiento=diasAvisoVencimiento; }

    public void setDiasAvisoVencimiento(Integer dias) { this.diasAvisoVencimiento=dias; }
    public Long getId() { return id; }
    public Integer getDiasAvisoVencimiento() { return diasAvisoVencimiento; }
}
