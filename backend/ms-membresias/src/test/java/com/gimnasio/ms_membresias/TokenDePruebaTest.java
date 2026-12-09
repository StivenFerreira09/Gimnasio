package com.gimnasio.ms_membresias;

import java.time.Instant;
import java.util.List;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.JwsHeader;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.ImmutableJWKSet;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.OctetSequenceKey;

class TokenDePruebaTest {

    private String token(String sub, String rol, List<String> permisos) {
        var key = new SecretKeySpec(System.getenv("JWT_SECRET").getBytes(), "HmacSHA256");
        var jwk = new OctetSequenceKey.Builder(key).algorithm(JWSAlgorithm.HS256).build();
        var encoder = new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(jwk)));
        return encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                JwtClaimsSet.builder()
                        .subject(sub)
                        .claim("rol", rol)
                        .claim("permisos", permisos)
                        .issuedAt(Instant.now())
                        .expiresAt(Instant.now().plusSeconds(7200))
                        .build())).getTokenValue();
    }

    @Test
    void imprimirTokens() {
        org.junit.jupiter.api.Assumptions.assumeTrue(System.getenv("JWT_SECRET") != null,
                "Sin JWT_SECRET en el entorno se omite (para no romper builds de otros)");
        System.out.println("ADMIN=" + token("1", "Administrador", List.of(
                "TIPO_MEMBRESIA_CREAR", "TIPO_MEMBRESIA_CONSULTAR", "TIPO_MEMBRESIA_CONFIGURAR",
                "BENEFICIO_GESTIONAR", "MEMBRESIA_ASIGNAR", "MEMBRESIA_RENOVAR",
                "MEMBRESIA_CONSULTAR_CLIENTE", "MEMBRESIA_CONSULTAR_ESTADO")));
        System.out.println("CLIENTE=" + token("1", "Cliente",
                List.of("MEMBRESIA_CONSULTAR_CLIENTE")));
    }
}
