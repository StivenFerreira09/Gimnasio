package com.gimnasio.autenticacion.exception;

// Excepción para cuando se pide crear un usuario con un rol que la operación no permite.
public class RolNoPermitidoException extends RuntimeException {

    // Recibe el rol pedido y arma el mensaje
    public RolNoPermitidoException(String rol) {
        super("Esta operación no está permitida para usuarios con rol " + rol);
    }
}