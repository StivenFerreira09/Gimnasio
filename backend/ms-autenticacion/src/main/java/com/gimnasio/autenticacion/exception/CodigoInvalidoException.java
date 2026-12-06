package com.gimnasio.autenticacion.exception;

// Excepción para cuando no hay un código vigente: no se ha pedido, ya se usó,
// venció o se agotaron los 3 intentos
public class CodigoInvalidoException extends RuntimeException {

    public CodigoInvalidoException() {
        super("El código no es válido, venció o se agotaron los intentos. Solicite un código nuevo.");
    }
}