package com.gimnasio.ms_membresias.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.gimnasio.ms_membresias.entity.Beneficio;

public interface BeneficioRepository extends JpaRepository<Beneficio, Long> {
    boolean existsByNombre(String nombre);
    boolean existsByNombreAndIdNot(String nombre, Long id);
}
