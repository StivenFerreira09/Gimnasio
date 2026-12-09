package com.gimnasio.ms_membresias.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.gimnasio.ms_membresias.entity.Actividad;

public interface ActividadRepository extends JpaRepository<Actividad, Long> {} // SOLO lecturas