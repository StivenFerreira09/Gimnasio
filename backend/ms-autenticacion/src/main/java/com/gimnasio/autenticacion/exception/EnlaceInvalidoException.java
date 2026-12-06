package com.gimnasio.autenticacion.exception;

// Excepción para cuando el enlace de creación no existe, ya se usó o ya venció
public class EnlaceInvalidoException extends RuntimeException {

    public EnlaceInvalidoException() {
        super("El enlace no es válido o ya venció. Puede crear su contraseña mediante la recuperación de contraseña.");
    }
}