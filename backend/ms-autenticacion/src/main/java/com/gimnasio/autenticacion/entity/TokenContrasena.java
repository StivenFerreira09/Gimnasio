package com.gimnasio.autenticacion.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

// Tabla token_contrasena: enlace de creación o código de recuperación
@Entity
@Table(name = "token_contrasena")
public class TokenContrasena {

    public static final int MAX_INTENTOS = 3;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_token")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false)
    private TipoToken tipo;

    @Column(name = "token_hash", nullable = false, length = 255)
    private String tokenHash;

    @Column(name = "fecha_expiracion", nullable = false)
    private LocalDateTime fechaExpiracion;

    @Column(name = "intentos_fallidos", nullable = false)
    private int intentosFallidos = 0;

    @Column(name = "fecha_uso")
    private LocalDateTime fechaUso;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    protected TokenContrasena() {
    }

    public TokenContrasena(Usuario usuario, TipoToken tipo, String tokenHash, LocalDateTime fechaExpiracion) {
        this.usuario = usuario;
        this.tipo = tipo;
        this.tokenHash = tokenHash;
        this.fechaExpiracion = fechaExpiracion;
    }

    @PrePersist
    void alCrear() {
        if (fechaCreacion == null) {
            fechaCreacion = LocalDateTime.now();
        }
    }

    // Sin usar, sin vencer y, si es de recuperación, con menos de 3 intentos
    public boolean esValido(LocalDateTime ahora) {
        boolean intentosDisponibles = tipo != TipoToken.Recuperacion || intentosFallidos < MAX_INTENTOS;
        return fechaUso == null && fechaExpiracion.isAfter(ahora) && intentosDisponibles;
    }

    public void marcarUsado(LocalDateTime ahora) {
        this.fechaUso = ahora;
    }

    // Suma un intento fallido. Al llegar a 3 el código deja de ser válido
    public void registrarIntentoFallido() {
        if (intentosFallidos < MAX_INTENTOS) {
            intentosFallidos++;
        }
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public TipoToken getTipo() {
        return tipo;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public LocalDateTime getFechaExpiracion() {
        return fechaExpiracion;
    }

    public int getIntentosFallidos() {
        return intentosFallidos;
    }

    public LocalDateTime getFechaUso() {
        return fechaUso;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
}