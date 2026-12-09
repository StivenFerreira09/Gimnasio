package com.gimnasio.ms_notificaciones.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.gimnasio.ms_notificaciones.dto.CodigoRecuperacionRequest;
import com.gimnasio.ms_notificaciones.dto.EnlaceContrasenaRequest;
import com.gimnasio.ms_notificaciones.service.NotificacionService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/internal/notificaciones")
public class InternalNotificacionController {

    private final NotificacionService service;

    public InternalNotificacionController(NotificacionService service) { this.service = service; }

    @PostMapping("/enlace-contrasena")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void enlace(@Valid @RequestBody EnlaceContrasenaRequest request) {
        service.enviarEnlaceContrasena(request.correo(), request.enlace());
    }

    @PostMapping("/codigo-recuperacion")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void codigo(@Valid @RequestBody CodigoRecuperacionRequest request) {
        service.enviarCodigoRecuperacion(request.correo(), request.codigo());
    }
}
