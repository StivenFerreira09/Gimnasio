package com.gimnasio.autenticacion.exception;

// Excepción para cuando el correo no corresponde a ninguna cuenta registrada
public class IdentidadNoVerificadaException extends RuntimeException {

    public IdentidadNoVerificadaException() {
        super("No fue posible verificar la identidad");
    }
}