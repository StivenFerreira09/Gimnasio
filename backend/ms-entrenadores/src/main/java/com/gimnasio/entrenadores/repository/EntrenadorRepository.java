package com.gimnasio.entrenadores.repository;

import com.gimnasio.entrenadores.entity.Entrenador;
import java.util.*;
import org.springframework.data.repository.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
public interface EntrenadorRepository extends Repository<Entrenador,Long> {
     String SELECT="SELECT u.id_usuario AS idUsuario,u.nombre AS nombre,u.documento AS documento,u.correo AS correo,u.telefono AS telefono,u.estado AS estado FROM entrenador t JOIN usuario u ON u.id_usuario=t.id_usuario";
     interface Ficha { Long getIdUsuario(); String getNombre(); String getDocumento(); String getCorreo(); String getTelefono(); String getEstado(); }
     @Query(value=SELECT+" ORDER BY u.nombre,u.id_usuario",nativeQuery=true) List<Ficha> listar();
     @Query(value=SELECT+" WHERE u.id_usuario=:id",nativeQuery=true) Optional<Ficha> ficha(@Param("id") Long id);
     @Query(value="SELECT COUNT(*) FROM usuario WHERE (correo=:correo OR documento=:documento) AND (:id IS NULL OR id_usuario<>:id)",nativeQuery=true)
     long duplicados(@Param("correo") String correo,@Param("documento") String documento,@Param("id") Long id);

     @Query(value="SELECT p.id_programacion AS idProgramacion,u.id_usuario AS idEntrenador,u.nombre AS nombre FROM programacion p JOIN entrenador e ON e.id_usuario=p.id_entrenador JOIN usuario u ON u.id_usuario=e.id_usuario WHERE p.id_programacion=:id",nativeQuery=true)
     Optional<Asignado> asignado(@Param("id") Long id);
     interface Asignado { Long getIdProgramacion(); Long getIdEntrenador(); String getNombre(); }
     @Query(value="SELECT COUNT(*) FROM programacion WHERE id_entrenador=:id AND estado='Programada'",nativeQuery=true)
     long programadas(@Param("id") Long id);
}
