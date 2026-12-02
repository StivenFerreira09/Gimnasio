package com.gimnasio.autenticacion.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gimnasio.autenticacion.entity.Permiso;

// Acceso a la tabla permiso
public interface PermisoRepository extends JpaRepository<Permiso, Long> {

    // Busca un permiso por su nombre
    Optional<Permiso> findByNombre(String nombre);
}