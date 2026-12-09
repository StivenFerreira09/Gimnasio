package com.gimnasio.ms_membresias.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

@Entity
@Table(name = "cliente")
@Immutable
public class Cliente {
    @Id @Column(name = "id_usuario")
    private Long idUsuario;

    public Long getIdUsuario() { return idUsuario; }
}
