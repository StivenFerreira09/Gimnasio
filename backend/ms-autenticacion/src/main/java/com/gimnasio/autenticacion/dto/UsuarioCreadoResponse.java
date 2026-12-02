package com.gimnasio.autenticacion.dto;

import com.gimnasio.autenticacion.entity.NombreRol;
import com.gimnasio.autenticacion.entity.Usuario;

public record UsuarioCreadoResponse(
        Long idUsuario,
        String correo,
        NombreRol rol) {

    public static UsuarioCreadoResponse desde(Usuario usuario) {
        return new UsuarioCreadoResponse(
                usuario.getId(),
                usuario.getCorreo(),
                usuario.getRol().getNombre());
    }
}