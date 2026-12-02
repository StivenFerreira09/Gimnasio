package com.gimnasio.autenticacion.exception;

// Excepción para cuando se intenta registrar un dato que ya existe 
public class DatoDuplicadoException extends RuntimeException {

    // Nombre del campo repetido para indicarle al frontend qué corregir
    private String campo;

    // Recibe el campo y arma el mensaje
    public DatoDuplicadoException(String campo) {
        super("Ya existe un usuario con ese " + campo);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}