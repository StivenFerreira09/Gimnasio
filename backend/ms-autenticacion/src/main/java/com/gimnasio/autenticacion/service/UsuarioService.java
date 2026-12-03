package com.gimnasio.autenticacion.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gimnasio.autenticacion.dto.CambiarEstadoRequest;
import com.gimnasio.autenticacion.dto.CrearUsuarioRequest;
import com.gimnasio.autenticacion.dto.EditarUsuarioRequest;
import com.gimnasio.autenticacion.dto.UsuarioCreadoResponse;
import com.gimnasio.autenticacion.dto.UsuarioResponse;
import com.gimnasio.autenticacion.entity.EstadoUsuario;
import com.gimnasio.autenticacion.entity.NombreRol;
import com.gimnasio.autenticacion.entity.Rol;
import com.gimnasio.autenticacion.entity.TipoToken;
import com.gimnasio.autenticacion.entity.TokenContrasena;
import com.gimnasio.autenticacion.entity.Usuario;
import com.gimnasio.autenticacion.exception.DatoDuplicadoException;
import com.gimnasio.autenticacion.exception.RolNoPermitidoException;
import com.gimnasio.autenticacion.exception.UsuarioNoEncontradoException;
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
        // 0. Desde los otros microservicios solo se crean Clientes y Entrenadores
        validarRolPermitido(datos.getRol());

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

        // 3. Se crea el usuario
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
        tokenContrasena.setFechaExpiracion(LocalDateTime.now().plusHours(24)); // vence en 24 horas (RN-56)
        tokenContrasenaRepository.save(tokenContrasena);

        // 5. PENDIENTE: enviar el token a ms-notificaciones para que llegue al correo

        // 6. Se arma la respuesta con los datos del usuario creado
        return new UsuarioCreadoResponse(usuarioGuardado.getIdUsuario(), usuarioGuardado.getCorreo(),
                rol.getNombre());
    }

    // Edita los datos personales de un cliente o entrenador
    @Transactional
    public UsuarioResponse editar(Long idUsuario, EditarUsuarioRequest datos) {
        // 1. El usuario debe existir
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new UsuarioNoEncontradoException(idUsuario));

        // 2. Por esta vía solo se editan clientes y entrenadores
        validarRolPermitido(usuario.getRol().getNombre());

        String correo = datos.getCorreo().trim().toLowerCase();
        String documento = datos.getDocumento().trim();

        // 3. El correo y el documento no pueden pertenecer a OTRO usuario
        if (usuarioRepository.existsByCorreoAndIdUsuarioNot(correo, idUsuario)) {
            throw new DatoDuplicadoException("correo");
        }
        if (usuarioRepository.existsByDocumentoAndIdUsuarioNot(documento, idUsuario)) {
            throw new DatoDuplicadoException("documento");
        }

        // 4. Se actualizan los datos y se guarda
        usuario.setNombre(datos.getNombre().trim());
        usuario.setDocumento(documento);
        usuario.setCorreo(correo);
        usuario.setTelefono(datos.getTelefono());
        Usuario usuarioGuardado = usuarioRepository.save(usuario);

        return convertirAResponse(usuarioGuardado);
    }

    // Activa o desactiva un cliente o entrenador
    @Transactional
    public UsuarioResponse cambiarEstado(Long idUsuario, CambiarEstadoRequest datos) {
        // 1. El usuario debe existir
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new UsuarioNoEncontradoException(idUsuario));

        // 2. Por esta vía solo se cambia el estado de clientes y entrenadores
        validarRolPermitido(usuario.getRol().getNombre());

        // 3. Se cambia el estado y se guarda
        usuario.setEstado(datos.getEstado());
        Usuario usuarioGuardado = usuarioRepository.save(usuario);

        return convertirAResponse(usuarioGuardado);
    }

    // Revisa que el rol sea Cliente o Entrenador; si no, lanza la excepción
    private void validarRolPermitido(NombreRol rol) {
        if (rol != NombreRol.Cliente && rol != NombreRol.Entrenador) {
            throw new RolNoPermitidoException(rol.toString());
        }
    }

    // Convierte la entidad Usuario en el DTO de respuesta
    private UsuarioResponse convertirAResponse(Usuario usuario) {
        return new UsuarioResponse(usuario.getIdUsuario(), usuario.getNombre(), usuario.getDocumento(),
                usuario.getCorreo(), usuario.getTelefono(), usuario.getRol().getNombre(), usuario.getEstado());
    }
}