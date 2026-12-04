package com.gimnasio.autenticacion.service;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

// Revisa si el token del usuario tiene un permiso
// Se usa cuando el permiso depende de los datos (ej: crear un Cliente o un Entrenador)
// y no se puede fijar con @PreAuthorize.
@Component
public class PermisoValidador {

    // Si el token no tiene el permiso, lanza AccessDeniedException
    public void exigir(Jwt jwt, String permiso) {
        List<String> permisos = jwt.getClaimAsStringList("permisos");
        if (permisos == null || !permisos.contains(permiso)) {
            throw new AccessDeniedException("No tiene el permiso " + permiso);
        }
    }
}