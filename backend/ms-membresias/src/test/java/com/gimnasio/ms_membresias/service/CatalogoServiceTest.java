package com.gimnasio.ms_membresias.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.gimnasio.ms_membresias.dto.ConfigTipoRequest;
import com.gimnasio.ms_membresias.dto.TipoMembresiaRequest;
import com.gimnasio.ms_membresias.entity.Actividad;
import com.gimnasio.ms_membresias.entity.Beneficio;
import com.gimnasio.ms_membresias.entity.TipoMembresia;
import com.gimnasio.ms_membresias.entity.TipoMembresiaActividad;
import com.gimnasio.ms_membresias.entity.TipoMembresiaBeneficio;
import com.gimnasio.ms_membresias.exception.ReglaNegocioException;
import com.gimnasio.ms_membresias.repository.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CatalogoServiceTest {

    @Mock TipoMembresiaRepository tipoRepo;
    @Mock BeneficioRepository beneficioRepo;
    @Mock ActividadRepository actividadRepo;
    @Mock TipoMembresiaActividadRepository tmaRepo;
    @Mock TipoMembresiaBeneficioRepository tmbRepo;
    @InjectMocks CatalogoService service;

    private TipoMembresia tipoConUnidad() {
        TipoMembresia t = new TipoMembresia();
        t.setUnidadDuracion(TipoMembresia.UnidadDuracion.Dias);
        return t;
    }

    @Test
    void crearTipoDuplicadoFalla() {
        when(tipoRepo.existsByNombre("Mensual")).thenReturn(true);
        assertThrows(ReglaNegocioException.class, () -> service.crearTipo(
                new TipoMembresiaRequest("Mensual", new BigDecimal("1"), 1, TipoMembresia.UnidadDuracion.Dias)));
    }

    @Test
    void configurarTipoExigeLimiteYPeriodoJuntos() {
        when(tipoRepo.findById(1L)).thenReturn(Optional.of(tipoConUnidad()));
        when(actividadRepo.findById(1L)).thenReturn(Optional.of(mock(Actividad.class)));
        ConfigTipoRequest req = new ConfigTipoRequest(
                List.of(new ConfigTipoRequest.ActividadConfig(1L, 3, null)), null);
        assertThrows(ReglaNegocioException.class, () -> service.configurarTipo(1L, req));
    }

    @Test
    void configurarTipoGuardaActividadesYBeneficios() {
        when(tipoRepo.findById(1L)).thenReturn(Optional.of(tipoConUnidad()));
        when(actividadRepo.findById(1L)).thenReturn(Optional.of(mock(Actividad.class)));
        when(beneficioRepo.findById(1L)).thenReturn(Optional.of(mock(Beneficio.class)));
        ConfigTipoRequest req = new ConfigTipoRequest(
                List.of(new ConfigTipoRequest.ActividadConfig(1L, 3, TipoMembresiaActividad.PeriodoLimite.Semana)),
                List.of(new ConfigTipoRequest.BeneficioConfig(1L, "1 por mes")));
        service.configurarTipo(1L, req);
        verify(tmaRepo).eliminarPorTipo(1L);
        verify(tmbRepo).eliminarPorTipo(1L);
        verify(tmaRepo).save(any(TipoMembresiaActividad.class));
        verify(tmbRepo).save(any(TipoMembresiaBeneficio.class));
    }
}
