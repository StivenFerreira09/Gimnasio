package com.gimnasio.autenticacion.exception;

// Excepción para cuando el correo no existe, la contraseña no coincide
// o el usuario aún no ha creado su contraseña.
public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException() {
        super("Correo o contraseña incorrectos");
    }
}