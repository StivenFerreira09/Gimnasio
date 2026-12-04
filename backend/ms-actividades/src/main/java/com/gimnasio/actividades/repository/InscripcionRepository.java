package com.gimnasio.actividades.repository;

import com.gimnasio.actividades.entity.Inscripcion;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface InscripcionRepository extends JpaRepository<Inscripcion,Long> {
    @Query(value="SELECT COUNT(*) FROM inscripcion WHERE id_programacion=:programacion AND estado='Activa'",nativeQuery=true)
    long activasDeProgramacion(@Param("programacion") Long programacion);

    // RN-42: una sola inscripcion activa por cliente y programacion.
    @Query(value="SELECT COUNT(*) FROM inscripcion WHERE id_cliente=:cliente AND id_programacion=:programacion AND estado='Activa'",nativeQuery=true)
    long activasDelCliente(@Param("cliente") Long cliente,@Param("programacion") Long programacion);

    // Consulta 4 (RN-40): inscripciones activas del cliente en una actividad dentro de la ventana del limite.
    @Query(value="SELECT COUNT(*) FROM inscripcion i JOIN programacion p ON p.id_programacion=i.id_programacion "
        +"WHERE i.id_cliente=:cliente AND p.id_actividad=:actividad AND i.estado='Activa' "
        +"AND i.fecha_inscripcion BETWEEN :desde AND :hasta",nativeQuery=true)
    long usadasEnPeriodo(@Param("cliente") Long cliente,@Param("actividad") Long actividad,
        @Param("desde") LocalDate desde,@Param("hasta") LocalDate hasta);

    interface Inscrito { Long getIdInscripcion(); Long getIdCliente(); String getNombre(); String getDocumento(); String getFechaInscripcion(); }

    // RF-17
    @Query(value="SELECT i.id_inscripcion AS idInscripcion,i.id_cliente AS idCliente,u.nombre AS nombre,u.documento AS documento,"
        +"CAST(i.fecha_inscripcion AS CHAR) AS fechaInscripcion FROM inscripcion i JOIN usuario u ON u.id_usuario=i.id_cliente "
        +"WHERE i.id_programacion=:programacion AND i.estado='Activa' ORDER BY u.nombre,i.id_inscripcion",nativeQuery=true)
    List<Inscrito> inscritos(@Param("programacion") Long programacion);

    // RF-19: inscripciones activas del cliente, ordenadas como su semana.
    @Query(value="SELECT i.* FROM inscripcion i JOIN programacion p ON p.id_programacion=i.id_programacion "
        +"WHERE i.id_cliente=:cliente AND i.estado='Activa' ORDER BY p.dia_semana,p.hora_inicio,i.id_inscripcion",nativeQuery=true)
    List<Inscripcion> activasDe(@Param("cliente") Long cliente);

    // RN-43: al cancelar la programacion se cancelan sus inscripciones activas en la misma transaccion.
    @Modifying(flushAutomatically=true,clearAutomatically=true)
    @Query("update Inscripcion i set i.estado=com.gimnasio.actividades.entity.Inscripcion.Estado.Cancelada "
        +"where i.idProgramacion=:programacion and i.estado=com.gimnasio.actividades.entity.Inscripcion.Estado.Activa")
    int cancelarDeProgramacion(@Param("programacion") Long programacion);
}
