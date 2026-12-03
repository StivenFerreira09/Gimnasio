package com.gimnasio.autenticacion.exception;

// Excepción para cuando no existe un usuario con el id pedido.
public class UsuarioNoEncontradoException extends RuntimeException {

    // Recibe el id buscado y arma el mensaje
    public UsuarioNoEncontradoException(Long idUsuario) {
        super("No se encontró el usuario con ID: " + idUsuario);
    }
}