package com.gimnasio.entrenadores.repository;

import com.gimnasio.entrenadores.entity.HorarioEntrenador;
import java.util.*;
import java.time.LocalTime;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface HorarioRepository extends JpaRepository<HorarioEntrenador,Long> {
     List<HorarioEntrenador> findByIdEntrenadorOrderByDiaSemanaAscHoraInicioAsc(Long id);
     @Modifying @Query("delete from HorarioEntrenador h where h.idEntrenador=:id") void borrar(@Param("id") Long id);
     @Query(value="SELECT id_usuario FROM entrenador WHERE id_usuario=:id FOR UPDATE",nativeQuery=true) Optional<Long> bloquear(@Param("id") Long id);
     interface Programada { String getDiaSemana(); String getHoraInicio(); String getHoraFin(); }
     @Query(value="SELECT dia_semana AS diaSemana,CAST(hora_inicio AS CHAR) AS horaInicio,CAST(hora_fin AS CHAR) AS horaFin FROM programacion WHERE id_entrenador=:id AND estado='Programada'",nativeQuery=true)
     List<Programada> programadas(@Param("id") Long id);
}
