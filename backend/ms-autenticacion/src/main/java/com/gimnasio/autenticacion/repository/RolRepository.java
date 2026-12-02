package com.gimnasio.autenticacion.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gimnasio.autenticacion.entity.NombreRol;
import com.gimnasio.autenticacion.entity.Rol;

// Acceso a la tabla rol
public interface RolRepository extends JpaRepository<Rol, Long> {

    // Busca un rol por su nombre
    Optional<Rol> findByNombre(NombreRol nombre);
}