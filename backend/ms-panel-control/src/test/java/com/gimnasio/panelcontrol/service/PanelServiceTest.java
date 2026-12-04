package com.gimnasio.panelcontrol.service;

import com.gimnasio.panelcontrol.dto.ConfiguracionAviso;
import com.gimnasio.panelcontrol.entity.Configuracion;
import com.gimnasio.panelcontrol.repository.*;
import java.time.*;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PanelServiceTest {
    // 2 de diciembre de 2026 a las 22:00 en Bogota (ya es 3 de diciembre en UTC)
    private final Clock reloj=Clock.fixed(Instant.parse("2026-12-03T03:00:00Z"),ZoneId.of("America/Bogota"));
    private final IndicadoresRepository indicadores=mock(IndicadoresRepository.class);
    private final ConfiguracionRepository configuracion=mock(ConfiguracionRepository.class);
    private final PanelService servicio=new PanelService(indicadores,configuracion,reloj);
    private final LocalDate hoy=LocalDate.of(2026,12,2);

    @Test void indicadoresUsanLaFechaDeBogotaYLosDiasConfigurados() {
        when(configuracion.findById(1L)).thenReturn(Optional.of(new Configuracion(7)));
        when(indicadores.clientesActivos()).thenReturn(40L);
        when(indicadores.membresiasActivas(hoy)).thenReturn(30L);
        when(indicadores.membresiasVencidas(hoy)).thenReturn(5L);
        when(indicadores.membresiasProximasAVencer(hoy,LocalDate.of(2026,12,9))).thenReturn(4L);
        when(indicadores.actividadesProgramadas()).thenReturn(12L);
        var r=servicio.indicadores();
        assertEquals(hoy,r.fechaCorte());
        assertEquals(7,r.diasAvisoVencimiento());
        assertEquals(40L,r.clientesActivos());
        assertEquals(30L,r.membresiasActivas());
        assertEquals(5L,r.membresiasVencidas());
        assertEquals(4L,r.membresiasProximasAVencer());
        assertEquals(12L,r.actividadesProgramadas());
    }
    @Test void sinDatosDevuelveCerosRN29() {
        when(configuracion.findById(1L)).thenReturn(Optional.of(new Configuracion(7)));
        var r=servicio.indicadores();
        assertEquals(0L,r.clientesActivos()); assertEquals(0L,r.membresiasProximasAVencer());
    }
    @Test void sinFilaDeConfiguracionAvisa503() {
        when(configuracion.findById(1L)).thenReturn(Optional.empty());
        assertEquals(503,assertThrows(ResponseStatusException.class,servicio::indicadores).getStatusCode().value());
    }
    @Test void ceroDiasSeRechazaRN54() {
        assertEquals(400,assertThrows(ResponseStatusException.class,()->servicio.configurar(new ConfiguracionAviso(0))).getStatusCode().value());
        verify(configuracion,never()).save(any());
    }
    @Test void configurarActualizaLaFilaUnica() {
        var c=new Configuracion(7);
        when(configuracion.findById(1L)).thenReturn(Optional.of(c));
        when(configuracion.save(c)).thenReturn(c);
        assertEquals(15,servicio.configurar(new ConfiguracionAviso(15)).diasAvisoVencimiento());
        assertEquals(1L,c.getId());
        assertEquals(15,c.getDiasAvisoVencimiento());
    }
}
