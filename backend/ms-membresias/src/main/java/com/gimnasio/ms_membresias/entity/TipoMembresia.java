package com.gimnasio.ms_membresias.entity;

import java.math.BigDecimal;
import jakarta.persistence.*;

@Entity
@Table(name = "tipo_membresia")
public class TipoMembresia {
    public enum UnidadDuracion { Dias, Meses }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tipo_membresia")
    private Long id;
    @Column(nullable = false, length = 100)
    private String nombre;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;
    @Column(nullable = false)
    private Integer duracion;
    @Enumerated(EnumType.STRING)
    @Column(name = "unidad_duracion", nullable = false)
    private UnidadDuracion unidadDuracion;

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public Integer getDuracion() { return duracion; }
    public void setDuracion(Integer duracion) { this.duracion = duracion; }
    public UnidadDuracion getUnidadDuracion() { return unidadDuracion; }
    public void setUnidadDuracion(UnidadDuracion unidadDuracion) { this.unidadDuracion = unidadDuracion; }
}
