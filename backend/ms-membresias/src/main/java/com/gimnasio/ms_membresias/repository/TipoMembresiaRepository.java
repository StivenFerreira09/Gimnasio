package com.gimnasio.ms_membresias.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.gimnasio.ms_membresias.entity.TipoMembresia;

public interface TipoMembresiaRepository extends JpaRepository<TipoMembresia, Long> {
    boolean existsByNombre(String nombre);
}