package com.gimnasio.autenticacion.exception;

// Excepción para cuando un usuario inactivo intenta iniciar sesión
// Solo se lanza después de validar la contraseña.
public class UsuarioInactivoException extends RuntimeException {

    public UsuarioInactivoException() {
        super("Su cuenta está inactiva. Comuníquese con el gimnasio.");
    }
}