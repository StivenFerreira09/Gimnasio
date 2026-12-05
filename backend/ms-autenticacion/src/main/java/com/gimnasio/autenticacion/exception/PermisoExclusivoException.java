package com.gimnasio.autenticacion.exception;

// Excepción para cuando se intenta quitarle al Administrador uno de sus permisos exclusivos,
// o asignárselo a otro rol
public class PermisoExclusivoException extends RuntimeException {

    public PermisoExclusivoException(String permiso) {
        super("El permiso " + permiso
                + " es exclusivo del rol Administrador: no se le puede quitar ni asignar a otro rol");
    }
}