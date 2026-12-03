package com.gimnasio.autenticacion.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

// Clase de configuración: crea objetos que Spring debe tener listos para inyectar
@Configuration
public class PasswordConfig {

    // Crea el codificador de contraseñas con BCrypt
    @Bean // se guarda y se lo entrega a cualquier clase que lo pida en su constructor
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}