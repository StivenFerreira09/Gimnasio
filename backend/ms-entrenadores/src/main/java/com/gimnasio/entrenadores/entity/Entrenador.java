package com.gimnasio.entrenadores.entity;

import jakarta.persistence.*;
@Entity @Table(name="entrenador")
public class Entrenador {
     @Id @Column(name="id_usuario") private Long idUsuario;
     protected Entrenador() {}
     public Long getIdUsuario() { return idUsuario; }
}
