package com.gimnasio.ms_notificaciones.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.gimnasio.ms_notificaciones.entity.AvisoVencimiento;

public interface AvisoVencimientoRepository extends JpaRepository<AvisoVencimiento, Long> {
    boolean existsByIdMembresia(Long idMembresia);
}
