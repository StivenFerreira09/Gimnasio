package com.gimnasio.clientes.repository;

import com.gimnasio.clientes.entity.Cliente;
import java.util.*;
import org.springframework.data.repository.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
public interface ClienteRepository extends Repository<Cliente,Long> {
     String SELECT="SELECT u.id_usuario AS idUsuario,u.nombre AS nombre,u.documento AS documento,u.correo AS correo,u.telefono AS telefono,u.estado AS estado FROM cliente t JOIN usuario u ON u.id_usuario=t.id_usuario";
     interface Ficha { Long getIdUsuario(); String getNombre(); String getDocumento(); String getCorreo(); String getTelefono(); String getEstado(); }
     @Query(value=SELECT+" ORDER BY u.nombre,u.id_usuario",nativeQuery=true) List<Ficha> listar();
     @Query(value=SELECT+" WHERE u.id_usuario=:id",nativeQuery=true) Optional<Ficha> ficha(@Param("id") Long id);
     @Query(value="SELECT COUNT(*) FROM usuario WHERE (correo=:correo OR documento=:documento) AND (:id IS NULL OR id_usuario<>:id)",nativeQuery=true)
     long duplicados(@Param("correo") String correo,@Param("documento") String documento,@Param("id") Long id);

     @Query(value=SELECT+" WHERE INSTR(LOWER(u.nombre),LOWER(:criterio))>0 OR INSTR(u.documento,:criterio)>0 ORDER BY u.nombre,u.id_usuario",nativeQuery=true)
     List<Ficha> buscar(@Param("criterio") String criterio);
}
