package com.gimnasio.ms_membresias.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.gimnasio.ms_membresias.entity.TipoMembresiaBeneficio;

public interface TipoMembresiaBeneficioRepository
        extends JpaRepository<TipoMembresiaBeneficio, TipoMembresiaBeneficio.Id> {

    @Query("select t from TipoMembresiaBeneficio t where t.id.tipoMembresiaId = :tipoId")
    List<TipoMembresiaBeneficio> porTipo(@Param("tipoId") Long tipoId);

    @Modifying
    @Query("delete from TipoMembresiaBeneficio t where t.id.tipoMembresiaId = :tipoId")
    void eliminarPorTipo(@Param("tipoId") Long tipoId);
}
