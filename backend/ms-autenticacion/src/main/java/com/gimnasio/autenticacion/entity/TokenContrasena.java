package com.gimnasio.autenticacion.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// Entidad de la tabla token_contrasena
// Guarda los enlaces de creación y los códigos de recuperación
@Entity
@Table(name = "token_contrasena")
public class TokenContrasena {

    // Llave primaria; MySQL la genera con AUTO_INCREMENT
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_token")
    private Long idToken;

    @ManyToOne // Relación muchos a uno
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    // Tipo de token (Creacion o Recuperacion), guardado como texto
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false)
    private TipoToken tipo;

    // Hash SHA-256 del token; el token real solo viaja en el correo
    @Column(name = "token_hash", length = 255, nullable = false)
    private String tokenHash;

    // Fecha y hora en que el token deja de ser válido
    @Column(name = "fecha_expiracion", nullable = false)
    private LocalDateTime fechaExpiracion;

    // Intentos fallidos con un código de recuperación
    @Column(name = "intentos_fallidos", nullable = false)
    private Integer intentosFallidos;

    // Fecha en que se usó el token; null mientras no se haya usado
    @Column(name = "fecha_uso")
    private LocalDateTime fechaUso;

    // Fecha en que se generó el token
    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    // Constructor vacío: lo necesita JPA para crear el objeto
    public TokenContrasena() {
    }

    // Constructor con todos los campos
    public TokenContrasena(Long idToken, Usuario usuario, TipoToken tipo, String tokenHash,
            LocalDateTime fechaExpiracion, Integer intentosFallidos, LocalDateTime fechaUso,
            LocalDateTime fechaCreacion) {
        this.idToken = idToken;
        this.usuario = usuario;
        this.tipo = tipo;
        this.tokenHash = tokenHash;
        this.fechaExpiracion = fechaExpiracion;
        this.intentosFallidos = intentosFallidos;
        this.fechaUso = fechaUso;
        this.fechaCreacion = fechaCreacion;
    }

    // Getters y setters

    public Long getIdToken() {
        return idToken;
    }

    public void setIdToken(Long idToken) {
        this.idToken = idToken;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public TipoToken getTipo() {
        return tipo;
    }

    public void setTipo(TipoToken tipo) {
        this.tipo = tipo;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public void setTokenHash(String tokenHash) {
        this.tokenHash = tokenHash;
    }

    public LocalDateTime getFechaExpiracion() {
        return fechaExpiracion;
    }

    public void setFechaExpiracion(LocalDateTime fechaExpiracion) {
        this.fechaExpiracion = fechaExpiracion;
    }

    public Integer getIntentosFallidos() {
        return intentosFallidos;
    }

    public void setIntentosFallidos(Integer intentosFallidos) {
        this.intentosFallidos = intentosFallidos;
    }

    public LocalDateTime getFechaUso() {
        return fechaUso;
    }

    public void setFechaUso(LocalDateTime fechaUso) {
        this.fechaUso = fechaUso;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}