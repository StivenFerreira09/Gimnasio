package com.gimnasio.autenticacion.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.gimnasio.autenticacion.exception.CorreoNoEnviadoException;

// Llama a ms-notificaciones para enviar los correos de ms-autenticacion:
// el enlace para crear la contraseña y el código de recuperación.
// Los endpoints /internal de ms-notificaciones exigen la cabecera X-Internal-Key.
@Component
public class NotificacionesClient {

    // Datos que espera ms-notificaciones (EnlaceContrasenaRequest y CodigoRecuperacionRequest)
    private record EnlaceContrasena(String correo, String enlace) {
    }

    private record CodigoRecuperacion(String correo, String codigo) {
    }

    private RestClient http;
    private String claveInterna;

    // los valores vienen de application.properties (y estos del .env)
    public NotificacionesClient(@Value("${notificaciones.url}") String url,
            @Value("${notificaciones.clave-interna}") String claveInterna) {
        this.http = RestClient.builder().baseUrl(url).build();
        this.claveInterna = claveInterna;
    }

    // Envía el enlace para crear la contraseña
    public void enviarEnlaceContrasena(String correo, String enlace) {
        enviar("/internal/notificaciones/enlace-contrasena", new EnlaceContrasena(correo, enlace));
    }

    // Envía el código de recuperación de 6 dígitos
    public void enviarCodigoRecuperacion(String correo, String codigo) {
        enviar("/internal/notificaciones/codigo-recuperacion", new CodigoRecuperacion(correo, codigo));
    }

    // Hace la petición POST. Si ms-notificaciones no responde o responde con error,
    // se lanza CorreoNoEnviadoException: así el servicio que llama deshace lo que guardó
    private void enviar(String ruta, Object datos) {
        try {
            http.post()
                    .uri(ruta)
                    .header("X-Internal-Key", claveInterna)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(datos)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new CorreoNoEnviadoException(e);
        }
    }
}