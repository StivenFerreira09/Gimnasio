package com.gimnasio.autenticacion.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gimnasio.autenticacion.client.NotificacionesClient;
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
    private PermisoValidador permisoValidador;
    private NotificacionesClient notificacionesClient;
    private String urlFrontend; // dirección del frontend, para armar el enlace del correo

    public UsuarioService(UsuarioRepository usuarioRepository, RolRepository rolRepository,
            TokenContrasenaRepository tokenContrasenaRepository, TokenService tokenService,
            PermisoValidador permisoValidador, NotificacionesClient notificacionesClient,
            @Value("${frontend.url}") String urlFrontend) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.tokenContrasenaRepository = tokenContrasenaRepository;
        this.tokenService = tokenService;
        this.permisoValidador = permisoValidador;
        this.notificacionesClient = notificacionesClient;
        this.urlFrontend = urlFrontend;
    }

    // Crea un cliente o entrenador sin contraseña y su enlace para crearla
    // jwt: token del usuario que hace el registro
    @Transactional // si algo falla, no se guarda nada
    public UsuarioCreadoResponse crear(CrearUsuarioRequest datos, Jwt jwt) {
        // 0. Desde los otros microservicios solo se crean Clientes y Entrenadores
        validarRolPermitido(datos.getRol());

        // 0.1. Quien registra debe tener el permiso para ese rol
        exigirPermisoSegunRol(jwt, datos.getRol(), "CLIENTE_REGISTRAR", "ENTRENADOR_REGISTRAR");

        // Pasos 1 a 6: registrar el usuario
        return registrar(datos);
    }

    // Crea un administrador o recepcionista sin contraseña y su enlace para crearla
    // El permiso USUARIO_ADMINISTRATIVO_REGISTRAR se exige en el controlador
    @Transactional // si algo falla, no se guarda nada
    public UsuarioCreadoResponse crearAdministrativo(CrearUsuarioRequest datos) {
        // 0. Por esta vía solo se crean Administradores y Recepcionistas
        if (datos.getRol() != NombreRol.Administrador && datos.getRol() != NombreRol.Recepcionista) {
            throw new RolNoPermitidoException(datos.getRol().toString());
        }

        // Pasos 1 a 6: registrar el usuario
        return registrar(datos);
    }

    // Lista todos los usuarios ordenados por nombre.
    // Se usa para ver los datos de cada usuario y cambiarle el rol
    @Transactional(readOnly = true) // solo consulta, no modifica nada
    public List<UsuarioResponse> listar() {
        List<UsuarioResponse> usuarios = new ArrayList<>();
        for (Usuario usuario : usuarioRepository.findAll(Sort.by("nombre"))) {
            usuarios.add(convertirAResponse(usuario));
        }
        return usuarios;
    }

    // Busca un usuario por su id (Usuario – detalle)
    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long idUsuario) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new UsuarioNoEncontradoException(idUsuario));
        return convertirAResponse(usuario);
    }

    // Edita los datos personales de un cliente o entrenador
    // No cambia el rol, la contraseña ni el estado
    @Transactional
    public UsuarioResponse editar(Long idUsuario, EditarUsuarioRequest datos, Jwt jwt) {
        // 1. El usuario debe existir
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new UsuarioNoEncontradoException(idUsuario));

        // 2. Por esta vía solo se editan clientes y entrenadores
        validarRolPermitido(usuario.getRol().getNombre());

        // 2.1. Quien edita debe tener el permiso para ese rol
        exigirPermisoSegunRol(jwt, usuario.getRol().getNombre(), "CLIENTE_EDITAR", "ENTRENADOR_EDITAR");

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
    public UsuarioResponse cambiarEstado(Long idUsuario, CambiarEstadoRequest datos, Jwt jwt) {
        // 1. El usuario debe existir
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new UsuarioNoEncontradoException(idUsuario));

        // 2. Por esta vía solo se cambia el estado de clientes y entrenadores
        validarRolPermitido(usuario.getRol().getNombre());

        // 2.1. Quien cambia el estado debe tener el permiso para ese rol
        exigirPermisoSegunRol(jwt, usuario.getRol().getNombre(), "CLIENTE_CAMBIAR_ESTADO", "ENTRENADOR_CAMBIAR_ESTADO");

        // 3. Se cambia el estado y se guarda
        usuario.setEstado(datos.getEstado());
        Usuario usuarioGuardado = usuarioRepository.save(usuario);

        return convertirAResponse(usuarioGuardado);
    }

    // Registra el usuario: lo usan crear y crearAdministrativo después de validar
    // el rol
    private UsuarioCreadoResponse registrar(CrearUsuarioRequest datos) {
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
        tokenContrasena.setFechaExpiracion(LocalDateTime.now().plusHours(24));
        tokenContrasenaRepository.save(tokenContrasena);

        // 5. Se envía el enlace al correo con ms-notificaciones.
        // Si el correo no se puede enviar, se lanza la excepción y no se guarda nada:
        // así no queda un usuario sin forma de crear su contraseña
        String enlace = urlFrontend + "/crear-contrasena?token=" + token;
        notificacionesClient.enviarEnlaceContrasena(correo, enlace);

        // 6. Se arma la respuesta con los datos del usuario creado
        return new UsuarioCreadoResponse(usuarioGuardado.getIdUsuario(), usuarioGuardado.getCorreo(),
                rol.getNombre());
    }

    // Revisa que el rol sea Cliente o Entrenador; si no, lanza la excepción
    private void validarRolPermitido(NombreRol rol) {
        if (rol != NombreRol.Cliente && rol != NombreRol.Entrenador) {
            throw new RolNoPermitidoException(rol.toString());
        }
    }

    // Exige el permiso que corresponde al rol del usuario afectado:
    // si es Cliente, el permiso de cliente; si es Entrenador, el de entrenador.
    // Si el token no lo tiene, PermisoValidador lanza AccessDeniedException
    private void exigirPermisoSegunRol(Jwt jwt, NombreRol rol, String permisoCliente, String permisoEntrenador) {
        if (rol == NombreRol.Cliente) {
            permisoValidador.exigir(jwt, permisoCliente);
        } else {
            permisoValidador.exigir(jwt, permisoEntrenador);
        }
    }

    // Convierte la entidad Usuario en el DTO de respuesta (sin la contraseña)
    private UsuarioResponse convertirAResponse(Usuario usuario) {
        return new UsuarioResponse(usuario.getIdUsuario(), usuario.getNombre(), usuario.getDocumento(),
                usuario.getCorreo(), usuario.getTelefono(), usuario.getRol().getNombre(), usuario.getEstado());
    }
}