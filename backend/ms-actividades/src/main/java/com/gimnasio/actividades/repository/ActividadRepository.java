package com.gimnasio.actividades.repository;

import com.gimnasio.actividades.entity.Actividad;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActividadRepository extends JpaRepository<Actividad,Long> {
    List<Actividad> findAllByOrderByNombreAscIdAsc();
}
