package com.gimnasio.panelcontrol.repository;

import com.gimnasio.panelcontrol.entity.Configuracion;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

// Solo lectura de tablas de otros dominios (usuario, cliente, membresia, programacion), como permite
// la seccion 3.2 de Arquitectura.md. El resumen se calcula en cada consulta y no se guarda (HU-22, RN-27).
// Las membresias se clasifican por fecha_vencimiento, que manda sobre el estado guardado (seccion 30.3).
public interface IndicadoresRepository extends Repository<Configuracion,Long> {
    @Query(value="SELECT COUNT(*) FROM cliente c JOIN usuario u ON u.id_usuario=c.id_usuario WHERE u.estado='Activo'",nativeQuery=true)
    long clientesActivos();

    @Query(value="SELECT COUNT(*) FROM membresia WHERE estado='Activa' AND fecha_vencimiento>=:hoy",nativeQuery=true)
    long membresiasActivas(@Param("hoy") LocalDate hoy);

    @Query(value="SELECT COUNT(*) FROM membresia WHERE estado='Vencida' OR (estado='Activa' AND fecha_vencimiento<:hoy)",nativeQuery=true)
    long membresiasVencidas(@Param("hoy") LocalDate hoy);

    // Consulta 2 del documento de base de datos (RN-28): vencen entre hoy y hoy + dias de aviso.
    @Query(value="SELECT COUNT(*) FROM membresia WHERE estado='Activa' AND fecha_vencimiento BETWEEN :hoy AND :limite",nativeQuery=true)
    long membresiasProximasAVencer(@Param("hoy") LocalDate hoy,@Param("limite") LocalDate limite);

    @Query(value="SELECT COUNT(*) FROM programacion WHERE estado='Programada'",nativeQuery=true)
    long actividadesProgramadas();
}
