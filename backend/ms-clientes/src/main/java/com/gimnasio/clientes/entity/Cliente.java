package com.gimnasio.clientes.entity;

import jakarta.persistence.*;
@Entity @Table(name="cliente")
public class Cliente {
     @Id @Column(name="id_usuario") private Long idUsuario;
     protected Cliente() {}
     public Long getIdUsuario() { return idUsuario; }
}
