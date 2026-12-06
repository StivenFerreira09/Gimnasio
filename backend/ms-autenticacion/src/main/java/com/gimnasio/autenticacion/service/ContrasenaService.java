package com.gimnasio.autenticacion.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gimnasio.autenticacion.dto.CrearContrasenaRequest;
import com.gimnasio.autenticacion.dto.RestablecerContrasenaRequest;
import com.gimnasio.autenticacion.dto.SolicitarCodigoRequest;
import com.gimnasio.autenticacion.entity.TipoToken;
import com.gimnasio.autenticacion.entity.TokenContrasena;
import com.gimnasio.autenticacion.entity.Usuario;
import com.gimnasio.autenticacion.exception.CodigoIncorrectoException;
import com.gimnasio.autenticacion.exception.CodigoInvalidoException;
import com.gimnasio.autenticacion.exception.ContrasenasNoCoincidenException;
import com.gimnasio.autenticacion.exception.EnlaceInvalidoException;
import com.gimnasio.autenticacion.exception.IdentidadNoVerificadaException;
import com.gimnasio.autenticacion.repository.TokenContrasenaRepository;
import com.gimnasio.autenticacion.repository.UsuarioRepository;

// Servicio de contraseñas: crearla desde el enlace y recuperarla con código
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

        // 4. Si el usuario ya tiene contraseña el enlace ya no sirve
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

    // Genera el código de recuperación y lo guarda protegido
    @Transactional
    public void solicitarCodigo(SolicitarCodigoRequest datos) {
        String correo = datos.getCorreo().trim().toLowerCase();

        // 1. El correo debe pertenecer a una cuenta registrada
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new IdentidadNoVerificadaException());

        LocalDateTime ahora = LocalDateTime.now();

        // 2. Se invalidan los códigos anteriores que no se usaron: solo vale el último
        List<TokenContrasena> anteriores = tokenContrasenaRepository
                .findByUsuario_IdUsuarioAndTipoAndFechaUsoIsNull(usuario.getIdUsuario(), TipoToken.Recuperacion);
        for (TokenContrasena anterior : anteriores) {
            anterior.setFechaUso(ahora);
            tokenContrasenaRepository.save(anterior);
        }

        // 3. Se genera el código de 6 dígitos y se guarda con BCrypt
        String codigo = tokenService.generarCodigo();

        TokenContrasena token = new TokenContrasena();
        token.setUsuario(usuario);
        token.setTipo(TipoToken.Recuperacion);
        token.setTokenHash(passwordEncoder.encode(codigo));
        token.setIntentosFallidos(0);
        token.setFechaCreacion(ahora);
        token.setFechaExpiracion(ahora.plusMinutes(15)); // vence en 15 minutos
        tokenContrasenaRepository.save(token);

        // 4. PENDIENTE: enviar el código a ms-notificaciones para que llegue al correo
    }

    // Cambia la contraseña con el código de recuperación
    // noRollbackFor: si el código es incorrecto, el intento fallido SÍ debe quedar
    // guardado
    // aunque se lance la excepción; sin esto, Spring desharía el guardado del
    // contador.
    @Transactional(noRollbackFor = { CodigoIncorrectoException.class, CodigoInvalidoException.class })
    public void restablecerContrasena(RestablecerContrasenaRequest datos) {
        // 1. La contraseña y su confirmación deben coincidir
        if (!datos.getContrasena().equals(datos.getConfirmacion())) {
            throw new ContrasenasNoCoincidenException();
        }

        String correo = datos.getCorreo().trim().toLowerCase();

        // 2. El correo debe pertenecer a una cuenta registrada
        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new IdentidadNoVerificadaException());

        // 3. Se busca el código más reciente sin usar
        TokenContrasena token = tokenContrasenaRepository
                .findFirstByUsuario_IdUsuarioAndTipoAndFechaUsoIsNullOrderByFechaCreacionDesc(
                        usuario.getIdUsuario(), TipoToken.Recuperacion)
                .orElseThrow(() -> new CodigoInvalidoException());

        LocalDateTime ahora = LocalDateTime.now();

        // 4. No puede estar vencido ni haber agotado los 3 intentos
        if (token.getFechaExpiracion().isBefore(ahora) || token.getIntentosFallidos() >= 3) {
            throw new CodigoInvalidoException();
        }

        // 5. Se compara el código escrito con el hash guardado
        if (!passwordEncoder.matches(datos.getCodigo(), token.getTokenHash())) {
            int intentos = token.getIntentosFallidos() + 1;
            token.setIntentosFallidos(intentos);
            tokenContrasenaRepository.save(token);

            // Con el tercer intento fallido, el código queda invalidado
            if (intentos >= 3) {
                throw new CodigoInvalidoException();
            }
            throw new CodigoIncorrectoException(3 - intentos);
        }

        // 6. Se guarda la nueva contraseña con BCrypt
        usuario.setContrasena(passwordEncoder.encode(datos.getContrasena()));
        usuarioRepository.save(usuario);

        // 7. Se marca el código como usado: es de un solo uso
        token.setFechaUso(ahora);
        tokenContrasenaRepository.save(token);
    }
}