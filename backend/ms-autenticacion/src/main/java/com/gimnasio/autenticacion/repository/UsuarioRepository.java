package com.gimnasio.autenticacion.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gimnasio.autenticacion.entity.NombreRol;
import com.gimnasio.autenticacion.entity.Usuario;

// Acceso a la tabla usuario
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Busca un usuario por su correo
    Optional<Usuario> findByCorreo(String correo);

    // Indica si ya existe un usuario con ese correo
    boolean existsByCorreo(String correo);

    // Indica si ya existe un usuario con ese documento
    boolean existsByDocumento(String documento);

    // Indica si OTRO usuario (distinto al que se edita) ya tiene ese correo
    boolean existsByCorreoAndIdUsuarioNot(String correo, Long idUsuario);

    // Indica si OTRO usuario (distinto al que se edita) ya tiene ese documento
    boolean existsByDocumentoAndIdUsuarioNot(String documento, Long idUsuario);

    // Indica si existe al menos un usuario con ese rol
    boolean existsByRol_Nombre(NombreRol nombre);
}