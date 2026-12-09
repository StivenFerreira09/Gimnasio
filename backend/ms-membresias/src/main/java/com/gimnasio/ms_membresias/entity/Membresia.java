package com.gimnasio.ms_membresias.entity;

import java.time.LocalDate;
import jakarta.persistence.*;

@Entity
@Table(name = "membresia")
public class Membresia {
    public enum Estado { Activa, Vencida, Reemplazada }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_membresia")
    private Long id;
    @Column(name = "id_cliente", nullable = false)
    private Long clienteId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_tipo_membresia", nullable = false)
    private TipoMembresia tipoMembresia;
    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;
    @Column(name = "fecha_vencimiento", nullable = false)
    private LocalDate fechaVencimiento;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Estado estado = Estado.Activa;

    public Long getId() { return id; }
    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }
    public TipoMembresia getTipoMembresia() { return tipoMembresia; }
    public void setTipoMembresia(TipoMembresia tipoMembresia) { this.tipoMembresia = tipoMembresia; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDate fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
}