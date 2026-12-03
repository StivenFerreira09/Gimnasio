package com.gimnasio.actividades.repository;

import com.gimnasio.actividades.entity.Espacio;
import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface EspacioRepository extends JpaRepository<Espacio,Long> {
    List<Espacio> findAllByOrderByNombreAscIdAsc();

    // Serializa las programaciones de un mismo espacio para que dos administradores
    // no guarden a la vez dos actividades cruzadas (RN-14).
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select e from Espacio e where e.id=:id")
    Optional<Espacio> bloquear(@Param("id") Long id);
}
