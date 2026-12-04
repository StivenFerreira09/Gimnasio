package com.gimnasio.actividades.repository;

import com.gimnasio.actividades.entity.Programacion;
import jakarta.persistence.LockModeType;
import java.time.LocalTime;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ProgramacionRepository extends JpaRepository<Programacion,Long> {
    String DETALLE="SELECT p.id_programacion AS idProgramacion,p.id_actividad AS idActividad,a.nombre_actividad AS actividad,"
        +"p.dia_semana AS diaSemana,CAST(p.hora_inicio AS CHAR) AS horaInicio,CAST(p.hora_fin AS CHAR) AS horaFin,"
        +"p.id_espacio AS idEspacio,e.nombre AS espacio,p.id_entrenador AS idEntrenador,u.nombre AS entrenador,p.estado AS estado,"
        +"a.capacidad_maxima AS capacidadMaxima,"
        +"(SELECT COUNT(*) FROM inscripcion i WHERE i.id_programacion=p.id_programacion AND i.estado='Activa') AS inscritos "
        +"FROM programacion p JOIN actividad a ON a.id_actividad=p.id_actividad JOIN espacio e ON e.id_espacio=p.id_espacio "
        +"JOIN usuario u ON u.id_usuario=p.id_entrenador";
    // dia_semana es ENUM: MySQL ordena por la posicion en el ENUM (Lunes primero).
    String ORDEN=" ORDER BY p.dia_semana,p.hora_inicio,p.id_programacion";

    interface Detalle {
        Long getIdProgramacion(); Long getIdActividad(); String getActividad(); String getDiaSemana();
        String getHoraInicio(); String getHoraFin(); Long getIdEspacio(); String getEspacio();
        Long getIdEntrenador(); String getEntrenador(); String getEstado(); Integer getCapacidadMaxima(); Long getInscritos();
    }

    @Query(value=DETALLE+" WHERE p.estado='Programada'"+ORDEN,nativeQuery=true) List<Detalle> programadas();
    @Query(value=DETALLE+" WHERE p.id_programacion=:id",nativeQuery=true) Optional<Detalle> detalle(@Param("id") Long id);
    // RF-18 y RN-25: solo las programaciones del entrenador que consulta.
    @Query(value=DETALLE+" WHERE p.id_entrenador=:entrenador AND p.estado='Programada'"+ORDEN,nativeQuery=true)
    List<Detalle> agenda(@Param("entrenador") Long entrenador);

    // Patron B (seccion 30.1 del documento de base de datos): serializa las inscripciones de una programacion.
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select p from Programacion p where p.id=:id")
    Optional<Programacion> bloquear(@Param("id") Long id);

    // Consulta 5 (RN-14): cruce en el mismo espacio. Bloques contiguos no se cruzan.
    @Query(value="SELECT COUNT(*) FROM programacion p WHERE p.id_espacio=:espacio AND p.dia_semana=:dia AND p.estado='Programada' "
        +"AND p.hora_inicio<:fin AND p.hora_fin>:inicio AND (:excluir IS NULL OR p.id_programacion<>:excluir)",nativeQuery=true)
    long crucesEspacio(@Param("espacio") Long espacio,@Param("dia") String dia,@Param("inicio") LocalTime inicio,
        @Param("fin") LocalTime fin,@Param("excluir") Long excluir);

    // Consulta 5 (RN-16): cruce del mismo entrenador.
    @Query(value="SELECT COUNT(*) FROM programacion p WHERE p.id_entrenador=:entrenador AND p.dia_semana=:dia AND p.estado='Programada' "
        +"AND p.hora_inicio<:fin AND p.hora_fin>:inicio AND (:excluir IS NULL OR p.id_programacion<>:excluir)",nativeQuery=true)
    long crucesEntrenador(@Param("entrenador") Long entrenador,@Param("dia") String dia,@Param("inicio") LocalTime inicio,
        @Param("fin") LocalTime fin,@Param("excluir") Long excluir);

    // Consulta 6 (RN-24): la programacion cabe en un bloque del horario fijo del entrenador.
    @Query(value="SELECT COUNT(*) FROM horario_entrenador h WHERE h.id_entrenador=:entrenador AND h.dia_semana=:dia "
        +"AND h.hora_inicio<=:inicio AND h.hora_fin>=:fin",nativeQuery=true)
    long bloquesQueContienen(@Param("entrenador") Long entrenador,@Param("dia") String dia,
        @Param("inicio") LocalTime inicio,@Param("fin") LocalTime fin);

    // RN-15 y RN-22: estado del usuario del entrenador. Bloquea la fila de entrenador para coordinarse
    // con ms-entrenadores, que bloquea la misma fila al redefinir el horario fijo (HorarioRepository.bloquear).
    @Query(value="SELECT u.estado FROM entrenador t JOIN usuario u ON u.id_usuario=t.id_usuario WHERE t.id_usuario=:id FOR UPDATE OF t",nativeQuery=true)
    Optional<String> estadoEntrenador(@Param("id") Long id);
}
