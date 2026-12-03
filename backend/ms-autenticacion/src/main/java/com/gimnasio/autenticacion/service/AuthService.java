package com.gimnasio.autenticacion.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gimnasio.autenticacion.dto.LoginRequest;
import com.gimnasio.autenticacion.dto.LoginResponse;
import com.gimnasio.autenticacion.entity.EstadoUsuario;
import com.gimnasio.autenticacion.entity.Permiso;
import com.gimnasio.autenticacion.entity.Usuario;
import com.gimnasio.autenticacion.exception.CredencialesInvalidasException;
import com.gimnasio.autenticacion.exception.UsuarioInactivoException;
import com.gimnasio.autenticacion.repository.UsuarioRepository;

// Servicio de inicio de sesión
@Service
public class AuthService {

    // inyecto las dependencias que necesita el servicio
    private UsuarioRepository usuarioRepository;
    private PasswordEncoder passwordEncoder;
    private JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // Valida las credenciales y devuelve el token con el rol y los permisos
    // readOnly = true: solo consulta. La transacción se necesita para cargar los
    // permisos del rol,
    // que se traen de la base solo cuando se piden (ManyToMany).
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest datos) {
        String correo = datos.getCorreo().trim().toLowerCase();

        // 1. Se busca el usuario por correo
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new CredencialesInvalidasException());

        // 2. Debe haber creado su contraseña y debe coincidir
        // matches() compara el texto escrito con el hash BCrypt guardado
        if (usuario.getContrasena() == null
                || !passwordEncoder.matches(datos.getContrasena(), usuario.getContrasena())) {
            throw new CredencialesInvalidasException();
        }

        // 3. Debe estar activo
        if (usuario.getEstado() != EstadoUsuario.Activo) {
            throw new UsuarioInactivoException();
        }

        // 4. Se arma la lista con los nombres de los permisos de su rol
        List<String> permisos = new ArrayList<>();
        for (Permiso permiso : usuario.getRol().getPermisos()) {
            permisos.add(permiso.getNombre());
        }

        // 5. Se genera el token y se arma la respuesta
        String token = jwtService.generarToken(usuario, permisos);
        return new LoginResponse(token, "Bearer", jwtService.getDuracionSegundos(), usuario.getIdUsuario(),
                usuario.getNombre(), usuario.getRol().getNombre(), permisos);
    }
}