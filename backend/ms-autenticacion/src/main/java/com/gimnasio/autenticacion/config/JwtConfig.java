package com.gimnasio.autenticacion.config;

import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

// Configuración del JWT: el firmador (para el login) y el validador (para las rutas protegidas).
@Configuration
public class JwtConfig {

    // Firmador: crea los tokens en el login (HS256)
    @Bean
    public JwtEncoder jwtEncoder(@Value("${jwt.secret}") String secret) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(crearClave(secret)));
    }

    // Validador: revisa que el token que llega tenga una firma válida y no esté
    // vencido
    @Bean
    public JwtDecoder jwtDecoder(@Value("${jwt.secret}") String secret) {
        return NimbusJwtDecoder.withSecretKey(crearClave(secret)).macAlgorithm(MacAlgorithm.HS256).build();
    }

    // Convierte el texto de JWT_SECRET en la clave HS256
    private SecretKey crearClave(String secret) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalArgumentException("JWT_SECRET debe tener al menos 32 caracteres para HS256");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }
}