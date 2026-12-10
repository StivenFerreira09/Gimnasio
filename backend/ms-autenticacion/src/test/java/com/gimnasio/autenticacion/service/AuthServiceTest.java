package com.gimnasio.autenticacion.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

import com.gimnasio.autenticacion.config.JwtConfig;
import com.gimnasio.autenticacion.dto.LoginRequest;
import com.gimnasio.autenticacion.dto.LoginResponse;
import com.gimnasio.autenticacion.entity.EstadoUsuario;
import com.gimnasio.autenticacion.entity.NombreRol;
import com.gimnasio.autenticacion.entity.Permiso;
import com.gimnasio.autenticacion.entity.Rol;
import com.gimnasio.autenticacion.entity.Usuario;
import com.gimnasio.autenticacion.exception.CredencialesInvalidasException;
import com.gimnasio.autenticacion.exception.UsuarioInactivoException;
import com.gimnasio.autenticacion.repository.UsuarioRepository;

// Pruebas del inicio de sesión (RF-25) y del token JWT que se entrega (RF-28).
// El repositorio es simulado (Mockito); el JWT y BCrypt son los reales, con una clave de prueba.
class AuthServiceTest {

    // Clave solo para las pruebas (mínimo 32 caracteres): no es la del .env
    private static final String CLAVE = "clave-de-prueba-de-ms-autenticacion-32";
    private static final String CONTRASENA = "Gimnasio2026";

    private UsuarioRepository usuarioRepository;
    private PasswordEncoder passwordEncoder;
    private JwtDecoder jwtDecoder;
    private AuthService authService;

    @BeforeEach
    void preparar() {
        usuarioRepository = mock(UsuarioRepository.class);
        passwordEncoder = new BCryptPasswordEncoder();
        JwtConfig jwtConfig = new JwtConfig();
        jwtDecoder = jwtConfig.jwtDecoder(CLAVE);
        JwtService jwtService = new JwtService(jwtConfig.jwtEncoder(CLAVE), 120);
        authService = new AuthService(usuarioRepository, passwordEncoder, jwtService);
    }

    @Test
    void loginCorrectoDevuelveTokenConRolYPermisos() {
        Usuario usuario = crearUsuario(EstadoUsuario.Activo, passwordEncoder.encode(CONTRASENA));
        when(usuarioRepository.findByCorreo("admin@gimnasio.com")).thenReturn(Optional.of(usuario));

        // El correo se escribe con espacios y mayúsculas: se normaliza antes de buscar
        LoginResponse respuesta = authService.login(new LoginRequest("  Admin@Gimnasio.com ", CONTRASENA));

        assertEquals("Bearer", respuesta.getTipo());
        assertEquals(7200, respuesta.getExpiraEnSegundos()); // 120 minutos
        assertEquals(3L, respuesta.getIdUsuario());
        assertEquals(NombreRol.Administrador, respuesta.getRol());
        assertEquals(List.of("CLIENTE_REGISTRAR", "DASHBOARD_CONSULTAR"), respuesta.getPermisos());

        // El token se valida con la misma clave y trae los datos del usuario
        Jwt token = jwtDecoder.decode(respuesta.getToken());
        assertEquals("3", token.getSubject());
        assertEquals("Administrador", token.getClaimAsString("rol"));
        assertEquals("admin@gimnasio.com", token.getClaimAsString("correo"));
        assertEquals(List.of("CLIENTE_REGISTRAR", "DASHBOARD_CONSULTAR"), token.getClaimAsStringList("permisos"));
        assertEquals(120, ChronoUnit.MINUTES.between(token.getIssuedAt(), token.getExpiresAt()));
    }

    @Test
    void tokenFirmadoNoSeAceptaConOtraClave() {
        Usuario usuario = crearUsuario(EstadoUsuario.Activo, passwordEncoder.encode(CONTRASENA));
        when(usuarioRepository.findByCorreo("admin@gimnasio.com")).thenReturn(Optional.of(usuario));
        String token = authService.login(new LoginRequest("admin@gimnasio.com", CONTRASENA)).getToken();

        JwtDecoder otroDecoder = new JwtConfig().jwtDecoder("otra-clave-distinta-de-32-caracteres-o-mas");

        assertThrows(JwtException.class, () -> otroDecoder.decode(token));
    }

    @Test
    void correoNoRegistradoEsCredencialInvalida() {
        when(usuarioRepository.findByCorreo("nadie@gimnasio.com")).thenReturn(Optional.empty());

        assertThrows(CredencialesInvalidasException.class,
                () -> authService.login(new LoginRequest("nadie@gimnasio.com", CONTRASENA)));
    }

    @Test
    void contrasenaIncorrectaEsCredencialInvalida() {
        Usuario usuario = crearUsuario(EstadoUsuario.Activo, passwordEncoder.encode(CONTRASENA));
        when(usuarioRepository.findByCorreo("admin@gimnasio.com")).thenReturn(Optional.of(usuario));

        assertThrows(CredencialesInvalidasException.class,
                () -> authService.login(new LoginRequest("admin@gimnasio.com", "otra-contrasena")));
    }

    @Test
    void usuarioSinContrasenaNoPuedeIniciarSesion() {
        // RN-56: aún no creó su contraseña desde el enlace
        Usuario usuario = crearUsuario(EstadoUsuario.Activo, null);
        when(usuarioRepository.findByCorreo("admin@gimnasio.com")).thenReturn(Optional.of(usuario));

        assertThrows(CredencialesInvalidasException.class,
                () -> authService.login(new LoginRequest("admin@gimnasio.com", CONTRASENA)));
    }

    @Test
    void usuarioInactivoNoPuedeIniciarSesion() {
        // RN-05: aunque la contraseña sea correcta
        Usuario usuario = crearUsuario(EstadoUsuario.Inactivo, passwordEncoder.encode(CONTRASENA));
        when(usuarioRepository.findByCorreo("admin@gimnasio.com")).thenReturn(Optional.of(usuario));

        assertThrows(UsuarioInactivoException.class,
                () -> authService.login(new LoginRequest("admin@gimnasio.com", CONTRASENA)));
    }

    // Administrador con dos permisos y el estado y la contraseña indicados
    private Usuario crearUsuario(EstadoUsuario estado, String contrasena) {
        Rol rol = new Rol(1L, NombreRol.Administrador, "Administrador", List.of(
                new Permiso(1L, "CLIENTE_REGISTRAR", "Registrar clientes"),
                new Permiso(2L, "DASHBOARD_CONSULTAR", "Consultar el panel")));
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(3L);
        usuario.setRol(rol);
        usuario.setCorreo("admin@gimnasio.com");
        usuario.setContrasena(contrasena);
        usuario.setNombre("Administrador inicial");
        usuario.setDocumento("1000000000");
        usuario.setEstado(estado);
        return usuario;
    }
}