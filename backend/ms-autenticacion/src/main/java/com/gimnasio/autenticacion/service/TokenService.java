package com.gimnasio.autenticacion.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.stereotype.Service;

// Servicio que genera los tokens de los enlaces y calcula su hash
@Service
public class TokenService {

    // Generador de números aleatorios seguro
    private SecureRandom random = new SecureRandom();

    // Genera el token que viaja en el enlace del correo
    public String generarToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        // Se convierte a texto que se puede poner en una URL
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    // Calcula el hash SHA-256 del token
    public String generarHash(String valor) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] resultado = digest.digest(valor.getBytes(StandardCharsets.UTF_8));
            // Se pasa a texto hexadecimal para guardarlo en token_hash
            return HexFormat.of().formatHex(resultado);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("El algoritmo SHA-256 no está disponible", e);
        }
    }

    // Genera un código de 6 dígitos para la recuperación de contraseña
    public String generarCodigo() {
        int numero = random.nextInt(1000000); // número al azar entre 0 y 999999
        return String.format("%06d", numero); // se completa con ceros a la izquierda hasta 6 dígitos
    }
}