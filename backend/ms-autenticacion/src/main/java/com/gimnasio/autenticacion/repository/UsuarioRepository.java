package com.gimnasio.autenticacion.repository;

import com.gimnasio.autenticacion.entity.Usuario;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreo(String correo);

    // Para el inicio de sesión: trae el usuario con su rol y los permisos del rol
    // en una sola consulta

    @EntityGraph(attributePaths = { "rol", "rol.permisos" })
    Optional<Usuario> findWithRolAndPermisosByCorreo(String correo);

    boolean existsByCorreo(String correo);

    boolean existsByDocumento(String documento);
}