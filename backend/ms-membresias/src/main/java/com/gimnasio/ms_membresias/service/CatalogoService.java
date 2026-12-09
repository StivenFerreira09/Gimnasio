package com.gimnasio.ms_membresias.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gimnasio.ms_membresias.dto.*;
import com.gimnasio.ms_membresias.entity.*;
import com.gimnasio.ms_membresias.exception.ReglaNegocioException;
import com.gimnasio.ms_membresias.exception.ResourceNotFoundException;
import com.gimnasio.ms_membresias.repository.*;

@Service
public class CatalogoService {

    private final TipoMembresiaRepository tipoRepo;
    private final BeneficioRepository beneficioRepo;
    private final ActividadRepository actividadRepo;
    private final TipoMembresiaActividadRepository tmaRepo;
    private final TipoMembresiaBeneficioRepository tmbRepo;

    public CatalogoService(TipoMembresiaRepository tipoRepo, BeneficioRepository beneficioRepo,
                           ActividadRepository actividadRepo, TipoMembresiaActividadRepository tmaRepo,
                           TipoMembresiaBeneficioRepository tmbRepo) {
        this.tipoRepo = tipoRepo;
        this.beneficioRepo = beneficioRepo;
        this.actividadRepo = actividadRepo;
        this.tmaRepo = tmaRepo;
        this.tmbRepo = tmbRepo;
    }

    @Transactional
    public TipoMembresiaResponse crearTipo(TipoMembresiaRequest req) {
        if (tipoRepo.existsByNombre(req.nombre())) {
            throw new ReglaNegocioException("Ya existe un tipo de membresía con ese nombre");
        }
        TipoMembresia t = new TipoMembresia();
        t.setNombre(req.nombre());
        t.setPrecio(req.precio());
        t.setDuracion(req.duracion());
        t.setUnidadDuracion(req.unidadDuracion());
        return TipoMembresiaResponse.from(tipoRepo.save(t));
    }

    @Transactional(readOnly = true)
    public List<TipoMembresiaResponse> listarTipos() {
        return tipoRepo.findAll().stream().map(TipoMembresiaResponse::from).toList();
    }

    @Transactional
    public TipoMembresiaResponse configurarTipo(Long tipoId, ConfigTipoRequest req) {
        TipoMembresia tipo = tipoRepo.findById(tipoId)
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de membresía no existe"));
        tmaRepo.eliminarPorTipo(tipoId);
        tmbRepo.eliminarPorTipo(tipoId);

        if (req.actividades() != null) {
            for (ConfigTipoRequest.ActividadConfig c : req.actividades()) {
                Actividad a = actividadRepo.findById(c.actividadId())
                        .orElseThrow(() -> new ResourceNotFoundException("Actividad no existe"));
                if ((c.limite() == null) != (c.periodoLimite() == null)) {
                    throw new ReglaNegocioException("limite y periodo_limite van ambos o ninguno (CHECK del schema)");
                }
                TipoMembresiaActividad tma = new TipoMembresiaActividad();
                tma.setTipoMembresia(tipo);
                tma.setActividad(a);
                tma.setLimite(c.limite());
                tma.setPeriodoLimite(c.periodoLimite());
                tmaRepo.save(tma);
            }
        }
        if (req.beneficios() != null) {
            for (ConfigTipoRequest.BeneficioConfig c : req.beneficios()) {
                Beneficio b = beneficioRepo.findById(c.beneficioId())
                        .orElseThrow(() -> new ResourceNotFoundException("Beneficio no existe"));
                TipoMembresiaBeneficio tmb = new TipoMembresiaBeneficio();
                tmb.setTipoMembresia(tipo);
                tmb.setBeneficio(b);
                tmb.setCantidad(c.cantidad());
                tmbRepo.save(tmb);
            }
        }
        return TipoMembresiaResponse.from(tipo);
    }

    @Transactional
    public BeneficioResponse crearBeneficio(BeneficioRequest req) {
        if (beneficioRepo.existsByNombre(req.nombre())) {
            throw new ReglaNegocioException("Ya existe un beneficio con ese nombre");
        }
        Beneficio b = new Beneficio();
        b.setNombre(req.nombre());
        b.setDescripcion(req.descripcion());
        return BeneficioResponse.from(beneficioRepo.save(b));
    }

    @Transactional(readOnly = true)
    public List<BeneficioResponse> listarBeneficios() {
        return beneficioRepo.findAll().stream().map(BeneficioResponse::from).toList();
    }

    @Transactional
    public BeneficioResponse actualizarBeneficio(Long id, BeneficioRequest req) {
        Beneficio b = beneficioRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Beneficio no existe"));
        if (beneficioRepo.existsByNombreAndIdNot(req.nombre(), id)) {
            throw new ReglaNegocioException("Ya existe otro beneficio con ese nombre");
        }
        b.setNombre(req.nombre());
        b.setDescripcion(req.descripcion());
        return BeneficioResponse.from(b);
    }

    @Transactional
    public BeneficioResponse cambiarEstadoBeneficio(Long id, Beneficio.Estado estado) {
        Beneficio b = beneficioRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Beneficio no existe"));
        b.setEstado(estado);
        return BeneficioResponse.from(b);
    }
}
