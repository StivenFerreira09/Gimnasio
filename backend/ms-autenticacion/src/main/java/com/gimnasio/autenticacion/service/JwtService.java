package com.gimnasio.autenticacion.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.gimnasio.autenticacion.entity.Usuario;

// Servicio que genera el token JWT al iniciar sesión
@Service
public class JwtService {

    // inyecto el firmador (viene del @Bean de JwtConfig) y la duración del token
    private JwtEncoder jwtEncoder;
    private long duracionMinutos;

    public JwtService(JwtEncoder jwtEncoder, @Value("${jwt.duracion-minutos}") long duracionMinutos) {
        this.jwtEncoder = jwtEncoder;
        this.duracionMinutos = duracionMinutos;
    }

    // Genera el token firmado con HS256 para el usuario
    public String generarToken(Usuario usuario, List<String> permisos) {
        Instant ahora = Instant.now();

        // Claims: los datos que viajan dentro del token
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("ms-autenticacion") // quién lo emitió
                .subject(usuario.getIdUsuario().toString()) // sub: id del usuario
                .issuedAt(ahora) // iat: cuándo se emitió
                .expiresAt(ahora.plus(duracionMinutos, ChronoUnit.MINUTES)) // exp: cuándo vence
                .claim("correo", usuario.getCorreo())
                .claim("rol", usuario.getRol().getNombre().toString()) // rol: ej "Administrador"
                .claim("permisos", permisos) // lista de nombres de permisos
                .build();

        // Encabezado: indica el algoritmo de firma
        JwsHeader encabezado = JwsHeader.with(MacAlgorithm.HS256).build();

        // Se firma y se devuelve el token como texto
        return jwtEncoder.encode(JwtEncoderParameters.from(encabezado, claims)).getTokenValue();
    }

    // Duración del token en segundos, para informarla en la respuesta
    public long getDuracionSegundos() {
        return duracionMinutos * 60;
    }
}