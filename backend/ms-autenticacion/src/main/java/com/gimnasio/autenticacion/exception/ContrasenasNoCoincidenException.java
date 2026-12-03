package com.gimnasio.autenticacion.exception;

// Excepción para cuando la contraseña y su confirmación no son iguales
public class ContrasenasNoCoincidenException extends RuntimeException {

    public ContrasenasNoCoincidenException() {
        super("La contraseña y su confirmación no coinciden");
    }
}