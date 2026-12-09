package com.gimnasio.ms_notificaciones.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.gimnasio.ms_notificaciones.entity.MembresiaLectura;

public interface MembresiaReadRepository extends JpaRepository<MembresiaLectura, Long> {

    @Query(value = """
            SELECT m.id_membresia AS idMembresia, u.correo AS correo, u.nombre AS nombre,
                   m.fecha_vencimiento AS fechaVencimiento
            FROM membresia m
            JOIN cliente c ON c.id_usuario = m.id_cliente
            JOIN usuario u ON u.id_usuario = c.id_usuario
            WHERE m.estado = 'Activa'
              AND m.fecha_vencimiento BETWEEN :hoy AND :limite
            """, nativeQuery = true)
    List<VencimientoProximo> proximosAVencer(@Param("hoy") LocalDate hoy,
                                             @Param("limite") LocalDate limite);

    interface VencimientoProximo {
        Long getIdMembresia();
        String getCorreo();
        String getNombre();
        LocalDate getFechaVencimiento();
    }
}