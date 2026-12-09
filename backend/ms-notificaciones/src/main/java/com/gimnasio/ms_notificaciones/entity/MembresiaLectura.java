package com.gimnasio.ms_notificaciones.entity;

import java.time.LocalDate;
import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

@Entity
@Table(name = "membresia")
@Immutable
public class MembresiaLectura {
    public enum Estado { Activa, Vencida, Reemplazada }

    @Id @Column(name = "id_membresia")
    private Long id;
    @Column(name = "id_cliente", nullable = false)
    private Long clienteId;
    @Column(name = "fecha_vencimiento", nullable = false)
    private LocalDate fechaVencimiento;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Estado estado;

    public Long getId() { return id; }
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public Estado getEstado() { return estado; }
}
