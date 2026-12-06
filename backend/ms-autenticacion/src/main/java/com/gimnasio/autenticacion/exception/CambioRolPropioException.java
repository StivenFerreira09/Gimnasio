package com.gimnasio.autenticacion.exception;

// Excepción para cuando un usuario intenta cambiar su propio rol
public class CambioRolPropioException extends RuntimeException {

    public CambioRolPropioException() {
        super("No puede cambiar su propio rol");
    }
}