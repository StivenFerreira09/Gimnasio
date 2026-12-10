package com.gimnasio.autenticacion.exception;

// Excepción para cuando ms-notificaciones no pudo enviar el correo
// (no está encendido, rechazó la clave interna o falló el envío)
public class CorreoNoEnviadoException extends RuntimeException {

    public CorreoNoEnviadoException(Throwable causa) {
        super("No se pudo enviar el correo. Intente de nuevo en unos minutos.", causa);
    }
}