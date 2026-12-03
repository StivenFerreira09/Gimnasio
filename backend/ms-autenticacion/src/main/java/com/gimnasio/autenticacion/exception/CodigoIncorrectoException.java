package com.gimnasio.autenticacion.exception;

// Excepción para cuando el código escrito no coincide, pero aún quedan intentos
public class CodigoIncorrectoException extends RuntimeException {

    // Recibe cuántos intentos le quedan al usuario y arma el mensaje
    public CodigoIncorrectoException(int intentosRestantes) {
        super("El código es incorrecto. Intentos restantes: " + intentosRestantes);
    }
}