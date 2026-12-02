package com.gimnasio.autenticacion.service;

import com.gimnasio.autenticacion.dto.CrearUsuarioRequest;
import com.gimnasio.autenticacion.dto.UsuarioCreadoResponse;
import com.gimnasio.autenticacion.entity.Rol;
import com.gimnasio.autenticacion.entity.TipoToken;
import com.gimnasio.autenticacion.entity.TokenContrasena;
import com.gimnasio.autenticacion.entity.Usuario;
import com.gimnasio.autenticacion.exception.DatoDuplicadoException;
import com.gimnasio.autenticacion.repository.RolRepository;
import com.gimnasio.autenticacion.repository.TokenContrasenaRepository;
import com.gimnasio.autenticacion.repository.UsuarioRepository;
import com.gimnasio.autenticacion.security.GeneradorToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class UsuarioService {

    private static final int HORAS_VIGENCIA_ENLACE = 24;

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final TokenContrasenaRepository tokenRepository;
    private final GeneradorToken generadorToken;

    public UsuarioService(UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            TokenContrasenaRepository tokenRepository,
            GeneradorToken generadorToken) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.tokenRepository = tokenRepository;
        this.generadorToken = generadorToken;
    }

    @Transactional
    public UsuarioCreadoResponse crear(CrearUsuarioRequest request) {
        String correo = request.correo().trim().toLowerCase();
        String documento = request.documento().trim();

        // 1. Correo y documento únicos
        if (usuarioRepository.existsByCorreo(correo)) {
            throw DatoDuplicadoException.correo();
        }
        if (usuarioRepository.existsByDocumento(documento)) {
            throw DatoDuplicadoException.documento();
        }

        // 2. Buscar el rol
        Rol rol = rolRepository.findByNombre(request.rol())
                .orElseThrow(() -> new IllegalStateException(
                        "El rol " + request.rol() + " no existe. Revisa los datos semilla."));

        // 3. Crear el usuario sin contraseña
        Usuario usuario = new Usuario(rol, correo, request.nombre().trim(), documento, request.telefono());
        usuarioRepository.save(usuario);

        // 4. Generar el enlace de creación de contraseña
        String token = generadorToken.generarToken();
        TokenContrasena tokenContrasena = new TokenContrasena(
                usuario,
                TipoToken.Creacion,
                generadorToken.hash(token),
                LocalDateTime.now().plusHours(HORAS_VIGENCIA_ENLACE));
        tokenRepository.save(tokenContrasena);

        return UsuarioCreadoResponse.desde(usuario);
    }
}