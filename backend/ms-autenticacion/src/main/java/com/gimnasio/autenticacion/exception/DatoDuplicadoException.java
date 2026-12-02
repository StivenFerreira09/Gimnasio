package com.gimnasio.autenticacion.exception;

public class DatoDuplicadoException extends RuntimeException {

    private final String campo;

    private DatoDuplicadoException(String campo, String mensaje) {
        super(mensaje);
        this.campo = campo;
    }

    public static DatoDuplicadoException correo() {
        return new DatoDuplicadoException("correo", "Ya existe un usuario con ese correo");
    }

    public static DatoDuplicadoException documento() {
        return new DatoDuplicadoException("documento", "Ya existe un usuario con ese documento");
    }

    public String getCampo() {
        return campo;
    }
} 