package com.gimnasio.ms_membresias;

import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.Test;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

class TokenDePruebaTest {

    private String token(String sub, String rol, List<String> permisos) throws Exception {
        JWSSigner signer = new MACSigner(System.getenv("JWT_SECRET").getBytes());
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(sub)
                .claim("rol", rol)
                .claim("permisos", permisos)
                .issueTime(new Date())
                .expirationTime(new Date(System.currentTimeMillis() + 7200000))
                .build();
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
        jwt.sign(signer);
        return jwt.serialize();
    }

    @Test
    void imprimirTokens() throws Exception {
        org.junit.jupiter.api.Assumptions.assumeTrue(System.getenv("JWT_SECRET") != null,
                "Sin JWT_SECRET en el entorno se omite");
        System.out.println("ADMIN=" + token("1", "Administrador", List.of(
                "TIPO_MEMBRESIA_CREAR", "TIPO_MEMBRESIA_CONSULTAR", "TIPO_MEMBRESIA_CONFIGURAR",
                "BENEFICIO_GESTIONAR", "MEMBRESIA_ASIGNAR", "MEMBRESIA_RENOVAR",
                "MEMBRESIA_CONSULTAR_CLIENTE", "MEMBRESIA_CONSULTAR_ESTADO")));
        System.out.println("CLIENTE=" + token("1", "Cliente",
                List.of("MEMBRESIA_CONSULTAR_CLIENTE")));
    }
}
