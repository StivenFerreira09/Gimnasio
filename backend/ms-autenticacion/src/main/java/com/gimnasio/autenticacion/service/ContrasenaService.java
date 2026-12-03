package com.gimnasio.autenticacion.service;

import java.time.LocalDateTime;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gimnasio.autenticacion.dto.CrearContrasenaRequest;
import com.gimnasio.autenticacion.entity.TipoToken;
import com.gimnasio.autenticacion.entity.TokenContrasena;
import com.gimnasio.autenticacion.entity.Usuario;
import com.gimnasio.autenticacion.exception.ContrasenasNoCoincidenException;
import com.gimnasio.autenticacion.exception.EnlaceInvalidoException;
import com.gimnasio.autenticacion.repository.TokenContrasenaRepository;
import com.gimnasio.autenticacion.repository.UsuarioRepository;

// Servicio para crear la contraseña desde el enlace
@Service
public class ContrasenaService {

    // inyecto las dependencias que necesita el servicio
    private TokenContrasenaRepository tokenContrasenaRepository;
    private UsuarioRepository usuarioRepository;
    private TokenService tokenService;
    private PasswordEncoder passwordEncoder; // viene del @Bean de PasswordConfig

    public ContrasenaService(TokenContrasenaRepository tokenContrasenaRepository,
            UsuarioRepository usuarioRepository, TokenService tokenService, PasswordEncoder passwordEncoder) {
        this.tokenContrasenaRepository = tokenContrasenaRepository;
        this.usuarioRepository = usuarioRepository;
        this.tokenService = tokenService;
        this.passwordEncoder = passwordEncoder;
    }

    // Crea la contraseña del usuario con el token del enlace
    @Transactional // la contraseña y el enlace usado se guardan juntos
    public void crearContrasena(CrearContrasenaRequest datos) {
        // 1. La contraseña y su confirmación deben coincidir
        if (!datos.getContrasena().equals(datos.getConfirmacion())) {
            throw new ContrasenasNoCoincidenException();
        }

        // 2. Se busca el enlace por el hash del token
        String tokenHash = tokenService.generarHash(datos.getToken());
        TokenContrasena token = tokenContrasenaRepository.findByTokenHashAndTipo(tokenHash, TipoToken.Creacion)
                .orElseThrow(() -> new EnlaceInvalidoException());

        // 3. El enlace no puede haberse usado ni estar vencido
        LocalDateTime ahora = LocalDateTime.now();
        if (token.getFechaUso() != null || token.getFechaExpiracion().isBefore(ahora)) {
            throw new EnlaceInvalidoException();
        }

        // 4. Si el usuario ya tiene contraseña (la creó con la recuperación), el
        // enlace ya no sirve
        Usuario usuario = token.getUsuario();
        if (usuario.getContrasena() != null) {
            throw new EnlaceInvalidoException();
        }

        // 5. Se guarda la contraseña con hash BCrypt
        usuario.setContrasena(passwordEncoder.encode(datos.getContrasena()));
        usuarioRepository.save(usuario);

        // 6. Se marca el enlace como usado: es de un solo uso
        token.setFechaUso(ahora);
        tokenContrasenaRepository.save(token);
    }
}