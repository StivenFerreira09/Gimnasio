package com.gimnasio.autenticacion.exception;

// Excepción para cuando no existe el registro buscado (ej: un rol o un permiso).
public class RecursoNoEncontradoException extends RuntimeException {

    // Recibe qué se buscaba y el id, y arma el mensaje
    public RecursoNoEncontradoException(String recurso, Long id) {
        super("No se encontró el " + recurso + " con ID: " + id);
    }
}