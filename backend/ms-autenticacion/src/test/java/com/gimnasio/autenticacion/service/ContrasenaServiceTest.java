package com.gimnasio.autenticacion.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.gimnasio.autenticacion.client.NotificacionesClient;
import com.gimnasio.autenticacion.dto.CrearContrasenaRequest;
import com.gimnasio.autenticacion.dto.RestablecerContrasenaRequest;
import com.gimnasio.autenticacion.dto.SolicitarCodigoRequest;
import com.gimnasio.autenticacion.dto.VerificarCodigoRequest;
import com.gimnasio.autenticacion.entity.EstadoUsuario;
import com.gimnasio.autenticacion.entity.TipoToken;
import com.gimnasio.autenticacion.entity.TokenContrasena;
import com.gimnasio.autenticacion.entity.Usuario;
import com.gimnasio.autenticacion.exception.CodigoIncorrectoException;
import com.gimnasio.autenticacion.exception.CodigoInvalidoException;
import com.gimnasio.autenticacion.exception.ContrasenasNoCoincidenException;
import com.gimnasio.autenticacion.exception.CorreoNoEnviadoException;
import com.gimnasio.autenticacion.exception.EnlaceInvalidoException;
import com.gimnasio.autenticacion.exception.IdentidadNoVerificadaException;
import com.gimnasio.autenticacion.repository.TokenContrasenaRepository;
import com.gimnasio.autenticacion.repository.UsuarioRepository;

// Pruebas de las contraseñas: crearla desde el enlace (RF-40) y recuperarla con código (RF-27).
// Repositorios y ms-notificaciones son simulados; TokenService y BCrypt son los reales.
class ContrasenaServiceTest {

    private static final String CORREO = "laura@gimnasio.com";
    private static final String NUEVA = "NuevaClave2026";
    private static final String CODIGO = "123456";

    private TokenContrasenaRepository tokenRepository;
    private UsuarioRepository usuarioRepository;
    private NotificacionesClient notificacionesClient;
    private TokenService tokenService;
    private PasswordEncoder passwordEncoder;
    private ContrasenaService contrasenaService;

    @BeforeEach
    void preparar() {
        tokenRepository = mock(TokenContrasenaRepository.class);
        usuarioRepository = mock(UsuarioRepository.class);
        notificacionesClient = mock(NotificacionesClient.class);
        tokenService = new TokenService();
        passwordEncoder = new BCryptPasswordEncoder();
        contrasenaService = new ContrasenaService(tokenRepository, usuarioRepository, tokenService,
                passwordEncoder, notificacionesClient);
    }

    // ---------- Crear contraseña desde el enlace ----------

    @Test
    void crearContrasenaGuardaElHashYMarcaElEnlaceComoUsado() {
        Usuario usuario = crearUsuario(null);
        TokenContrasena enlace = crearEnlace(usuario, LocalDateTime.now().plusHours(23), null);
        when(tokenRepository.findByTokenHashAndTipo(tokenService.generarHash("token-del-correo"), TipoToken.Creacion))
                .thenReturn(Optional.of(enlace));

        contrasenaService.crearContrasena(new CrearContrasenaRequest("token-del-correo", NUEVA, NUEVA));

        // Se guarda con BCrypt, nunca en texto plano
        assertTrue(passwordEncoder.matches(NUEVA, usuario.getContrasena()));
        assertNotNull(enlace.getFechaUso()); // el enlace es de un solo uso
        verify(usuarioRepository).save(usuario);
        verify(tokenRepository).save(enlace);
    }

    @Test
    void crearContrasenaRechazaConfirmacionDistinta() {
        // RN-57: se valida antes de buscar el enlace
        assertThrows(ContrasenasNoCoincidenException.class, () -> contrasenaService
                .crearContrasena(new CrearContrasenaRequest("token-del-correo", NUEVA, "OtraClave2026")));
        verifyNoInteractions(tokenRepository, usuarioRepository);
    }

    @Test
    void enlaceInexistenteEsInvalido() {
        when(tokenRepository.findByTokenHashAndTipo(anyString(), eq(TipoToken.Creacion))).thenReturn(Optional.empty());

        assertThrows(EnlaceInvalidoException.class, () -> contrasenaService
                .crearContrasena(new CrearContrasenaRequest("token-inventado", NUEVA, NUEVA)));
    }

    @Test
    void enlaceVencidoEsInvalido() {
        Usuario usuario = crearUsuario(null);
        TokenContrasena enlace = crearEnlace(usuario, LocalDateTime.now().minusMinutes(1), null);
        when(tokenRepository.findByTokenHashAndTipo(anyString(), eq(TipoToken.Creacion)))
                .thenReturn(Optional.of(enlace));

        assertThrows(EnlaceInvalidoException.class, () -> contrasenaService
                .crearContrasena(new CrearContrasenaRequest("token-del-correo", NUEVA, NUEVA)));
        assertNull(usuario.getContrasena());
    }

    @Test
    void enlaceYaUsadoEsInvalido() {
        Usuario usuario = crearUsuario(null);
        TokenContrasena enlace = crearEnlace(usuario, LocalDateTime.now().plusHours(23), LocalDateTime.now());
        when(tokenRepository.findByTokenHashAndTipo(anyString(), eq(TipoToken.Creacion)))
                .thenReturn(Optional.of(enlace));

        assertThrows(EnlaceInvalidoException.class, () -> contrasenaService
                .crearContrasena(new CrearContrasenaRequest("token-del-correo", NUEVA, NUEVA)));
    }

    // ---------- Solicitar código de recuperación (RF-27) ----------

    @Test
    void solicitarCodigoInvalidaLosAnterioresYEnviaElNuevo() {
        Usuario usuario = crearUsuario(passwordEncoder.encode("ClaveAnterior"));
        TokenContrasena anterior = crearCodigo(usuario, passwordEncoder.encode("654321"), 0,
                LocalDateTime.now().plusMinutes(10));
        when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.of(usuario));
        when(tokenRepository.findByUsuario_IdUsuarioAndTipoAndFechaUsoIsNull(5L, TipoToken.Recuperacion))
                .thenReturn(List.of(anterior));

        // El correo se escribe con espacios y mayúsculas: se normaliza
        contrasenaService.solicitarCodigo(new SolicitarCodigoRequest("  Laura@Gimnasio.com "));

        // Solo vale el último código: el anterior queda como usado
        assertNotNull(anterior.getFechaUso());

        // El código enviado por correo es de 6 dígitos y lo guardado es su hash, no el
        // código
        ArgumentCaptor<String> codigoEnviado = ArgumentCaptor.forClass(String.class);
        verify(notificacionesClient).enviarCodigoRecuperacion(eq(CORREO), codigoEnviado.capture());
        assertTrue(codigoEnviado.getValue().matches("\\d{6}"));

        ArgumentCaptor<TokenContrasena> guardados = ArgumentCaptor.forClass(TokenContrasena.class);
        verify(tokenRepository, times(2)).save(guardados.capture());
        TokenContrasena nuevo = guardados.getAllValues().get(1);
        assertEquals(TipoToken.Recuperacion, nuevo.getTipo());
        assertEquals(0, nuevo.getIntentosFallidos());
        assertTrue(passwordEncoder.matches(codigoEnviado.getValue(), nuevo.getTokenHash()));
        // Vence a los 15 minutos
        assertTrue(nuevo.getFechaExpiracion().isAfter(LocalDateTime.now().plusMinutes(14)));
        assertTrue(nuevo.getFechaExpiracion().isBefore(LocalDateTime.now().plusMinutes(16)));
    }

    @Test
    void solicitarCodigoConCorreoNoRegistrado() {
        when(usuarioRepository.findByCorreo("nadie@gimnasio.com")).thenReturn(Optional.empty());

        assertThrows(IdentidadNoVerificadaException.class,
                () -> contrasenaService.solicitarCodigo(new SolicitarCodigoRequest("nadie@gimnasio.com")));
        verifyNoInteractions(notificacionesClient);
    }

    @Test
    void siElCorreoNoSeEnviaLaSolicitudFalla() {
        // Con la excepción, @Transactional deshace lo guardado y los códigos anteriores
        // siguen vigentes
        Usuario usuario = crearUsuario(passwordEncoder.encode("ClaveAnterior"));
        when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.of(usuario));
        when(tokenRepository.findByUsuario_IdUsuarioAndTipoAndFechaUsoIsNull(5L, TipoToken.Recuperacion))
                .thenReturn(List.of());
        doThrow(new CorreoNoEnviadoException(new RuntimeException("sin conexión")))
                .when(notificacionesClient).enviarCodigoRecuperacion(eq(CORREO), anyString());

        assertThrows(CorreoNoEnviadoException.class,
                () -> contrasenaService.solicitarCodigo(new SolicitarCodigoRequest(CORREO)));
    }

    // ---------- Verificar el código ----------

    @Test
    void codigoCorrectoSeVerificaSinGastarlo() {
        Usuario usuario = crearUsuario(passwordEncoder.encode("ClaveAnterior"));
        TokenContrasena codigo = prepararCodigo(usuario, 0, LocalDateTime.now().plusMinutes(10));

        contrasenaService.verificarCodigo(new VerificarCodigoRequest(CORREO, CODIGO));

        // Sigue vigente para el paso de restablecer
        assertNull(codigo.getFechaUso());
        assertEquals(0, codigo.getIntentosFallidos());
    }

    @Test
    void codigoIncorrectoDescuentaUnIntento() {
        Usuario usuario = crearUsuario(passwordEncoder.encode("ClaveAnterior"));
        TokenContrasena codigo = prepararCodigo(usuario, 0, LocalDateTime.now().plusMinutes(10));

        CodigoIncorrectoException error = assertThrows(CodigoIncorrectoException.class,
                () -> contrasenaService.verificarCodigo(new VerificarCodigoRequest(CORREO, "000000")));

        assertEquals(1, codigo.getIntentosFallidos());
        assertTrue(error.getMessage().endsWith("Intentos restantes: 2"));
        verify(tokenRepository).save(codigo);
    }

    @Test
    void tercerIntentoFallidoInvalidaElCodigo() {
        Usuario usuario = crearUsuario(passwordEncoder.encode("ClaveAnterior"));
        TokenContrasena codigo = prepararCodigo(usuario, 2, LocalDateTime.now().plusMinutes(10));

        assertThrows(CodigoInvalidoException.class,
                () -> contrasenaService.verificarCodigo(new VerificarCodigoRequest(CORREO, "000000")));
        assertEquals(3, codigo.getIntentosFallidos());
    }

    @Test
    void codigoVencidoEsInvalidoAunqueSeaCorrecto() {
        Usuario usuario = crearUsuario(passwordEncoder.encode("ClaveAnterior"));
        prepararCodigo(usuario, 0, LocalDateTime.now().minusMinutes(1));

        assertThrows(CodigoInvalidoException.class,
                () -> contrasenaService.verificarCodigo(new VerificarCodigoRequest(CORREO, CODIGO)));
    }

    // ---------- Restablecer la contraseña ----------

    @Test
    void restablecerCambiaLaContrasenaYGastaElCodigo() {
        Usuario usuario = crearUsuario(passwordEncoder.encode("ClaveAnterior"));
        TokenContrasena codigo = prepararCodigo(usuario, 0, LocalDateTime.now().plusMinutes(10));

        contrasenaService.restablecerContrasena(new RestablecerContrasenaRequest(CORREO, CODIGO, NUEVA, NUEVA));

        assertTrue(passwordEncoder.matches(NUEVA, usuario.getContrasena()));
        assertNotNull(codigo.getFechaUso()); // el código es de un solo uso
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void restablecerConConfirmacionDistintaNoTocaNada() {
        assertThrows(ContrasenasNoCoincidenException.class, () -> contrasenaService.restablecerContrasena(
                new RestablecerContrasenaRequest(CORREO, CODIGO, NUEVA, "OtraClave2026")));
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    // ---------- Ayudas ----------

    // Usuario activo con id 5 y la contraseña indicada (null = aún no la ha creado)
    private Usuario crearUsuario(String contrasena) {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(5L);
        usuario.setCorreo(CORREO);
        usuario.setNombre("Laura Gómez");
        usuario.setDocumento("1075000000");
        usuario.setContrasena(contrasena);
        usuario.setEstado(EstadoUsuario.Activo);
        return usuario;
    }

    // Enlace de creación de contraseña con su vencimiento y su fecha de uso
    private TokenContrasena crearEnlace(Usuario usuario, LocalDateTime vence, LocalDateTime usado) {
        TokenContrasena enlace = new TokenContrasena();
        enlace.setUsuario(usuario);
        enlace.setTipo(TipoToken.Creacion);
        enlace.setTokenHash(tokenService.generarHash("token-del-correo"));
        enlace.setIntentosFallidos(0);
        enlace.setFechaCreacion(LocalDateTime.now().minusHours(1));
        enlace.setFechaExpiracion(vence);
        enlace.setFechaUso(usado);
        return enlace;
    }

    // Código de recuperación guardado con su hash BCrypt
    private TokenContrasena crearCodigo(Usuario usuario, String hash, int intentos, LocalDateTime vence) {
        TokenContrasena codigo = new TokenContrasena();
        codigo.setUsuario(usuario);
        codigo.setTipo(TipoToken.Recuperacion);
        codigo.setTokenHash(hash);
        codigo.setIntentosFallidos(intentos);
        codigo.setFechaCreacion(LocalDateTime.now().minusMinutes(5));
        codigo.setFechaExpiracion(vence);
        return codigo;
    }

    // Deja listo el código "123456" como el más reciente del usuario
    private TokenContrasena prepararCodigo(Usuario usuario, int intentos, LocalDateTime vence) {
        TokenContrasena codigo = crearCodigo(usuario, passwordEncoder.encode(CODIGO), intentos, vence);
        when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.of(usuario));
        when(tokenRepository.findFirstByUsuario_IdUsuarioAndTipoAndFechaUsoIsNullOrderByFechaCreacionDesc(
                5L, TipoToken.Recuperacion)).thenReturn(Optional.of(codigo));
        return codigo;
    }
}