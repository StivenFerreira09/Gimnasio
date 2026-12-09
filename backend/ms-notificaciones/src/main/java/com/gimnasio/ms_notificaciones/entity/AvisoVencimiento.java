package com.gimnasio.ms_notificaciones.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "aviso_vencimiento")
public class AvisoVencimiento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_aviso")
    private Long id;

    @Column(name = "id_membresia", nullable = false, unique = true) // RN-58: un aviso por membresía
    private Long idMembresia;

    @Column(name = "fecha_envio", nullable = false)
    private LocalDateTime fechaEnvio;

    public Long getId() { return id; }
    public Long getIdMembresia() { return idMembresia; }
    public void setIdMembresia(Long idMembresia) { this.idMembresia = idMembresia; }
    public LocalDateTime getFechaEnvio() { return fechaEnvio; }
    public void setFechaEnvio(LocalDateTime fechaEnvio) { this.fechaEnvio = fechaEnvio; }
}