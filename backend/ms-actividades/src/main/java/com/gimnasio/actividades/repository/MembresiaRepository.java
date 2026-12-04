package com.gimnasio.actividades.repository;

import com.gimnasio.actividades.entity.Inscripcion;
import java.time.LocalDate;
import java.util.*;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

// Solo lectura de tablas de ms-membresias (membresia, tipo_membresia_actividad), como indica
// la seccion 3.2 de Arquitectura.md. Este microservicio nunca escribe en ellas.
public interface MembresiaRepository extends Repository<Inscripcion,Long> {
    interface Vigente { Long getIdMembresia(); Long getIdTipoMembresia(); String getFechaInicio(); String getFechaVencimiento(); }
    interface Regla { Long getIdActividad(); Integer getLimite(); String getPeriodoLimite(); }

    // La fecha manda sobre el estado guardado, que puede llevar hasta un dia de atraso (seccion 30.3).
    @Query(value="SELECT id_membresia AS idMembresia,id_tipo_membresia AS idTipoMembresia,CAST(fecha_inicio AS CHAR) AS fechaInicio,"
        +"CAST(fecha_vencimiento AS CHAR) AS fechaVencimiento FROM membresia WHERE id_cliente=:cliente AND estado='Activa' "
        +"AND fecha_inicio<=:hoy AND fecha_vencimiento>=:hoy ORDER BY fecha_inicio DESC LIMIT 1",nativeQuery=true)
    Optional<Vigente> vigente(@Param("cliente") Long cliente,@Param("hoy") LocalDate hoy);

    @Query(value="SELECT id_actividad AS idActividad,limite AS limite,periodo_limite AS periodoLimite "
        +"FROM tipo_membresia_actividad WHERE id_tipo_membresia=:tipo",nativeQuery=true)
    List<Regla> reglas(@Param("tipo") Long tipo);
}
