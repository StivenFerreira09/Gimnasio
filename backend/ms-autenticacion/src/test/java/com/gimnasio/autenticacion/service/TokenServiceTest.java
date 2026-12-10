package com.gimnasio.autenticacion.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

// Pruebas de los tokens de los enlaces y de los códigos de recuperación
class TokenServiceTest {

    private final TokenService tokenService = new TokenService();

    @Test
    void cadaEnlaceTieneUnTokenDistintoQueSePuedePonerEnUnaUrl() {
        String primero = tokenService.generarToken();
        String segundo = tokenService.generarToken();

        assertNotEquals(primero, segundo);
        // 32 bytes en Base64 para URL sin relleno: 43 caracteres, sin + / ni =
        assertEquals(43, primero.length());
        assertTrue(primero.matches("[A-Za-z0-9_-]+"));
    }

    @Test
    void elHashEsSiempreIgualParaElMismoTokenYNoEsElToken() {
        String hash = tokenService.generarHash("token-del-correo");

        assertEquals(hash, tokenService.generarHash("token-del-correo"));
        assertNotEquals(hash, tokenService.generarHash("otro-token"));
        // SHA-256 en hexadecimal: 64 caracteres
        assertTrue(hash.matches("[0-9a-f]{64}"));
    }

    @Test
    void elCodigoSiempreTieneSeisDigitos() {
        for (int i = 0; i < 200; i++) {
            assertTrue(tokenService.generarCodigo().matches("\\d{6}"));
        }
    }
}