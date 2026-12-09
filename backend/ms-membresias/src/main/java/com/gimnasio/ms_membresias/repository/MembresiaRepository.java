package com.gimnasio.ms_membresias.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.gimnasio.ms_membresias.entity.Membresia;

public interface MembresiaRepository extends JpaRepository<Membresia, Long> {
    List<Membresia> findByClienteId(Long clienteId);
    List<Membresia> findByClienteIdAndEstado(Long clienteId, Membresia.Estado estado);
    boolean existsByClienteIdAndEstadoNot(Long clienteId, Membresia.Estado estado);
    List<Membresia> findByEstado(Membresia.Estado estado);
    List<Membresia> findByEstadoAndFechaVencimientoBetween(Membresia.Estado estado, LocalDate desde, LocalDate hasta);

    // Lectura de tabla de ms-panel-control (permitido): días de aviso RF-36
    @Query(value = "select dias_aviso_vencimiento from configuracion where id_configuracion = 1", nativeQuery = true)
    Integer diasAvisoVencimiento();
}
