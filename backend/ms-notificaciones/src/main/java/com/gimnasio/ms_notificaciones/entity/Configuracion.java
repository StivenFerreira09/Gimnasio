package com.gimnasio.ms_notificaciones.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

@Entity
@Table(name = "configuracion")
@Immutable
public class Configuracion {
    @Id @Column(name = "id_configuracion")
    private Long id;
    @Column(name = "dias_aviso_vencimiento", nullable = false)
    private Integer diasAvisoVencimiento;

    public Long getId() { return id; }
    public Integer getDiasAvisoVencimiento() { return diasAvisoVencimiento; }
}
