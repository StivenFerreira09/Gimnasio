package com.gimnasio.autenticacion.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gimnasio.autenticacion.dto.CrearUsuarioRequest;
import com.gimnasio.autenticacion.dto.UsuarioCreadoResponse;
import com.gimnasio.autenticacion.entity.EstadoUsuario;
import com.gimnasio.autenticacion.entity.Rol;
import com.gimnasio.autenticacion.entity.TipoToken;
import com.gimnasio.autenticacion.entity.TokenContrasena;
import com.gimnasio.autenticacion.entity.Usuario;
import com.gimnasio.autenticacion.exception.DatoDuplicadoException;
import com.gimnasio.autenticacion.repository.RolRepository;
import com.gimnasio.autenticacion.repository.TokenContrasenaRepository;
import com.gimnasio.autenticacion.repository.UsuarioRepository;

@Service
public class UsuarioService {

    // inyecto las dependencias que necesita el servicio
    private UsuarioRepository usuarioRepository;
    private RolRepository rolRepository;
    private TokenContrasenaRepository tokenContrasenaRepository;
    private TokenService tokenService;

    public UsuarioService(UsuarioRepository usuarioRepository, RolRepository rolRepository,
            TokenContrasenaRepository tokenContrasenaRepository, TokenService tokenService) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.tokenContrasenaRepository = tokenContrasenaRepository;
        this.tokenService = tokenService;
    }

    // Crea un usuario sin contraseña y su enlace para crearla
    @Transactional // si algo falla, no se guarda nada
    public UsuarioCreadoResponse crear(CrearUsuarioRequest datos) {
        // Se quitan espacios y el correo se pasa a minúsculas
        String correo = datos.getCorreo().trim().toLowerCase();
        String documento = datos.getDocumento().trim();

        // 1. El correo y el documento no pueden repetirse
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new DatoDuplicadoException("correo");
        }
        if (usuarioRepository.existsByDocumento(documento)) {
            throw new DatoDuplicadoException("documento");
        }

        // 2. Se busca el rol en la base
        Rol rol = rolRepository.findByNombre(datos.getRol())
                .orElseThrow(() -> new RuntimeException(
                        "El rol " + datos.getRol() + " no existe en la base de datos"));

        // 3. Se crea el usuario. La contraseña queda en null hasta que el usuario la
        // cree
        Usuario usuario = new Usuario();
        usuario.setRol(rol);
        usuario.setCorreo(correo);
        usuario.setNombre(datos.getNombre().trim());
        usuario.setDocumento(documento);
        usuario.setTelefono(datos.getTelefono());
        usuario.setEstado(EstadoUsuario.Activo);
        Usuario usuarioGuardado = usuarioRepository.save(usuario);

        // 4. Se genera el token del enlace
        String token = tokenService.generarToken();

        TokenContrasena tokenContrasena = new TokenContrasena();
        tokenContrasena.setUsuario(usuarioGuardado);
        tokenContrasena.setTipo(TipoToken.Creacion);
        tokenContrasena.setTokenHash(tokenService.generarHash(token));
        tokenContrasena.setIntentosFallidos(0);
        tokenContrasena.setFechaCreacion(LocalDateTime.now());
        tokenContrasena.setFechaExpiracion(LocalDateTime.now().plusHours(24));
        tokenContrasenaRepository.save(tokenContrasena);

        // 5. PENDIENTE: enviar el token a ms-notificaciones para que llegue al correo.
        // El token nunca se devuelve en la respuesta.

        // 6. Se arma la respuesta con los datos del usuario creado
        return new UsuarioCreadoResponse(usuarioGuardado.getIdUsuario(), usuarioGuardado.getCorreo(),
                rol.getNombre());
    }
}