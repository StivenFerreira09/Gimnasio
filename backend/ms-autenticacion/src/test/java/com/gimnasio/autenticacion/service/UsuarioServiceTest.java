package com.gimnasio.autenticacion.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;

import com.gimnasio.autenticacion.client.NotificacionesClient;
import com.gimnasio.autenticacion.dto.CrearUsuarioRequest;
import com.gimnasio.autenticacion.dto.UsuarioCreadoResponse;
import com.gimnasio.autenticacion.entity.EstadoUsuario;
import com.gimnasio.autenticacion.entity.NombreRol;
import com.gimnasio.autenticacion.entity.Rol;
import com.gimnasio.autenticacion.entity.TipoToken;
import com.gimnasio.autenticacion.entity.TokenContrasena;
import com.gimnasio.autenticacion.entity.Usuario;
import com.gimnasio.autenticacion.exception.CorreoNoEnviadoException;
import com.gimnasio.autenticacion.exception.DatoDuplicadoException;
import com.gimnasio.autenticacion.exception.RolNoPermitidoException;
import com.gimnasio.autenticacion.repository.RolRepository;
import com.gimnasio.autenticacion.repository.TokenContrasenaRepository;
import com.gimnasio.autenticacion.repository.UsuarioRepository;

// Pruebas del registro de usuarios: administrativos (RF-39) y clientes o entrenadores
// que piden ms-clientes y ms-entrenadores. Repositorios y ms-notificaciones son simulados.
class UsuarioServiceTest {

    private static final String URL_FRONTEND = "http://localhost:5173";

    private UsuarioRepository usuarioRepository;
    private RolRepository rolRepository;
    private TokenContrasenaRepository tokenRepository;
    private NotificacionesClient notificacionesClient;
    private TokenService tokenService;
    private UsuarioService usuarioService;

    @BeforeEach
    void preparar() {
        usuarioRepository = mock(UsuarioRepository.class);
        rolRepository = mock(RolRepository.class);
        tokenRepository = mock(TokenContrasenaRepository.class);
        notificacionesClient = mock(NotificacionesClient.class);
        tokenService = new TokenService();
        usuarioService = new UsuarioService(usuarioRepository, rolRepository, tokenRepository, tokenService,
                new PermisoValidador(), notificacionesClient, URL_FRONTEND);

        // Al guardar, la base le asigna el id 7 al usuario
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocacion -> {
            Usuario usuario = invocacion.getArgument(0);
            usuario.setIdUsuario(7L);
            return usuario;
        });
        for (NombreRol nombre : NombreRol.values()) {
            when(rolRepository.findByNombre(nombre))
                    .thenReturn(Optional.of(new Rol(1L, nombre, nombre.name(), List.of())));
        }
    }

    // ---------- Administrativos (RF-39) ----------

    @Test
    void registrarRecepcionistaSinContrasenaYEnviarElEnlace() {
        UsuarioCreadoResponse respuesta = usuarioService.crearAdministrativo(datos(NombreRol.Recepcionista));

        assertEquals(7L, respuesta.getIdUsuario());
        assertEquals("laura@gimnasio.com", respuesta.getCorreo()); // en minúsculas y sin espacios
        assertEquals(NombreRol.Recepcionista, respuesta.getRol());

        // RN-56: se crea activo y sin contraseña
        ArgumentCaptor<Usuario> usuarioGuardado = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(usuarioGuardado.capture());
        assertNull(usuarioGuardado.getValue().getContrasena());
        assertEquals(EstadoUsuario.Activo, usuarioGuardado.getValue().getEstado());

        // El enlace va a la pantalla /crear-contrasena del frontend
        ArgumentCaptor<String> enlace = ArgumentCaptor.forClass(String.class);
        verify(notificacionesClient).enviarEnlaceContrasena(eq("laura@gimnasio.com"), enlace.capture());
        assertTrue(enlace.getValue().startsWith(URL_FRONTEND + "/crear-contrasena?token="));

        // Se guarda el hash del token que viaja en el enlace, nunca el token, y vence
        // en 24 horas
        String token = enlace.getValue().substring((URL_FRONTEND + "/crear-contrasena?token=").length());
        ArgumentCaptor<TokenContrasena> tokenGuardado = ArgumentCaptor.forClass(TokenContrasena.class);
        verify(tokenRepository).save(tokenGuardado.capture());
        assertEquals(TipoToken.Creacion, tokenGuardado.getValue().getTipo());
        assertEquals(tokenService.generarHash(token), tokenGuardado.getValue().getTokenHash());
        assertTrue(tokenGuardado.getValue().getFechaExpiracion().isAfter(LocalDateTime.now().plusHours(23)));
        assertTrue(tokenGuardado.getValue().getFechaExpiracion().isBefore(LocalDateTime.now().plusHours(25)));
    }

    @Test
    void porLaViaAdministrativaNoSeRegistranClientes() {
        assertThrows(RolNoPermitidoException.class,
                () -> usuarioService.crearAdministrativo(datos(NombreRol.Cliente)));
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void correoRepetidoNoSeRegistra() {
        when(usuarioRepository.existsByCorreo("laura@gimnasio.com")).thenReturn(true);

        DatoDuplicadoException error = assertThrows(DatoDuplicadoException.class,
                () -> usuarioService.crearAdministrativo(datos(NombreRol.Recepcionista)));

        assertEquals("correo", error.getCampo());
        verify(usuarioRepository, never()).save(any(Usuario.class));
        verifyNoInteractions(notificacionesClient);
    }

    @Test
    void documentoRepetidoNoSeRegistra() {
        when(usuarioRepository.existsByDocumento("1075000000")).thenReturn(true);

        DatoDuplicadoException error = assertThrows(DatoDuplicadoException.class,
                () -> usuarioService.crearAdministrativo(datos(NombreRol.Administrador)));

        assertEquals("documento", error.getCampo());
    }

    @Test
    void siElCorreoNoSeEnviaElRegistroFalla() {
        // Con la excepción, @Transactional deshace el usuario y el token: no queda una
        // cuenta sin enlace
        doThrow(new CorreoNoEnviadoException(new RuntimeException("sin conexión")))
                .when(notificacionesClient).enviarEnlaceContrasena(anyString(), anyString());

        assertThrows(CorreoNoEnviadoException.class,
                () -> usuarioService.crearAdministrativo(datos(NombreRol.Recepcionista)));
    }

    // ---------- Clientes y entrenadores (llamada interna) ----------

    @Test
    void clienteSeRegistraConElPermisoDeCliente() {
        UsuarioCreadoResponse respuesta = usuarioService.crear(datos(NombreRol.Cliente), token("CLIENTE_REGISTRAR"));

        assertEquals(NombreRol.Cliente, respuesta.getRol());
        verify(notificacionesClient).enviarEnlaceContrasena(eq("laura@gimnasio.com"), anyString());
    }

    @Test
    void entrenadorExigeElPermisoDeEntrenador() {
        // Tener permiso para registrar clientes no alcanza para registrar entrenadores
        assertThrows(AccessDeniedException.class,
                () -> usuarioService.crear(datos(NombreRol.Entrenador), token("CLIENTE_REGISTRAR")));
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void porLaViaInternaNoSeRegistranAdministrativos() {
        assertThrows(RolNoPermitidoException.class,
                () -> usuarioService.crear(datos(NombreRol.Administrador), token("CLIENTE_REGISTRAR")));
    }

    // ---------- Ayudas ----------

    // Datos del formulario; el correo con espacios y mayúsculas para probar que se
    // normaliza
    private CrearUsuarioRequest datos(NombreRol rol) {
        return new CrearUsuarioRequest("  Laura@Gimnasio.com ", "Laura Gómez", "1075000000", null, rol);
    }

    // Token del usuario que hace el registro, con un solo permiso
    private Jwt token(String permiso) {
        return Jwt.withTokenValue("token-prueba").header("alg", "HS256")
                .subject("1").claim("rol", "Recepcionista").claim("permisos", List.of(permiso)).build();
    }
}