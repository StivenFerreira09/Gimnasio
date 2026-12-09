package com.gimnasio.ms_membresias.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.gimnasio.ms_membresias.entity.TipoMembresiaActividad;

public interface TipoMembresiaActividadRepository
        extends JpaRepository<TipoMembresiaActividad, TipoMembresiaActividad.Id> {

    @Query("select t from TipoMembresiaActividad t where t.id.tipoMembresiaId = :tipoId")
    List<TipoMembresiaActividad> porTipo(@Param("tipoId") Long tipoId);

    @Modifying
    @Query("delete from TipoMembresiaActividad t where t.id.tipoMembresiaId = :tipoId")
    void eliminarPorTipo(@Param("tipoId") Long tipoId);
}