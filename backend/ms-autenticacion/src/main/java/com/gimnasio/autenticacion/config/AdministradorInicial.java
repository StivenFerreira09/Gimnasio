package com.gimnasio.autenticacion.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.gimnasio.autenticacion.entity.EstadoUsuario;
import com.gimnasio.autenticacion.entity.NombreRol;
import com.gimnasio.autenticacion.entity.Rol;
import com.gimnasio.autenticacion.entity.Usuario;
import com.gimnasio.autenticacion.repository.RolRepository;
import com.gimnasio.autenticacion.repository.UsuarioRepository;

// Crea el primer Administrador al arrancar el servicio, si no existe ninguno
@Component
public class AdministradorInicial implements CommandLineRunner { // se ejecuta el método run una sola vez, justo después
                                                                 // de arrancar

    // Logger para escribir mensajes en la consola
    private static final Logger log = LoggerFactory.getLogger(AdministradorInicial.class);

    // inyecto las dependencias
    private UsuarioRepository usuarioRepository;
    private RolRepository rolRepository;
    private PasswordEncoder passwordEncoder;

    // Datos del administrador
    private String correo;
    private String contrasena;
    private String nombre;
    private String documento;

    // @Value: le pide a Spring el valor de una propiedad del application.properties
    public AdministradorInicial(UsuarioRepository usuarioRepository, RolRepository rolRepository,
            PasswordEncoder passwordEncoder,
            @Value("${gimnasio.admin.correo}") String correo,
            @Value("${gimnasio.admin.contrasena}") String contrasena,
            @Value("${gimnasio.admin.nombre}") String nombre,
            @Value("${gimnasio.admin.documento}") String documento) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.correo = correo;
        this.contrasena = contrasena;
        this.nombre = nombre;
        this.documento = documento;
    }

    @Override
    public void run(String... args) {
        // 1. Si ya existe al menos un Administrador, no se hace nada
        if (usuarioRepository.existsByRol_Nombre(NombreRol.Administrador)) {
            return;
        }

        // 2. Si faltan datos en el .env, se avisa y no se crea
        if (correo.isBlank() || contrasena.isBlank() || documento.isBlank()) {
            log.warn(
                    "No existe ningún Administrador y faltan ADMIN_CORREO, ADMIN_CONTRASENA o ADMIN_DOCUMENTO en el .env");
            return;
        }

        // 3. Se busca el rol Administrador
        Rol rol = rolRepository.findByNombre(NombreRol.Administrador)
                .orElseThrow(() -> new RuntimeException("El rol Administrador no existe en la base de datos"));

        // 4. Se crea el administrador con la contraseña en BCrypt
        Usuario administrador = new Usuario();
        administrador.setRol(rol);
        administrador.setCorreo(correo.trim().toLowerCase());
        administrador.setNombre(nombre.trim());
        administrador.setDocumento(documento.trim());
        administrador.setContrasena(passwordEncoder.encode(contrasena));
        administrador.setEstado(EstadoUsuario.Activo);
        usuarioRepository.save(administrador);

        // Se registra el correo, nunca la contraseña
        log.info("Se creó el primer Administrador con el correo {}", administrador.getCorreo());
    }
}