package com.gimnasio.actividades.service;

import com.gimnasio.actividades.repository.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PlanClienteTest {
    // Miercoles 2 de diciembre de 2026
    private final Clock reloj=Clock.fixed(Instant.parse("2026-12-02T15:00:00Z"),ZoneId.of("America/Bogota"));
    private final MembresiaRepository membresias=mock(MembresiaRepository.class);
    private final InscripcionRepository inscripciones=mock(InscripcionRepository.class);
    private final PlanCliente planes=new PlanCliente(membresias,inscripciones,reloj);

    static MembresiaRepository.Regla regla(long actividad,Integer limite,String periodo) {
        var r=mock(MembresiaRepository.Regla.class);
        when(r.getIdActividad()).thenReturn(actividad); when(r.getLimite()).thenReturn(limite); when(r.getPeriodoLimite()).thenReturn(periodo);
        return r;
    }

    @Test void ventanaSemanaVaDeLunesADomingo() {
        var v=PlanCliente.ventana("Semana",LocalDate.of(2026,12,2),null,null);
        assertEquals(LocalDate.of(2026,11,30),v[0]); assertEquals(LocalDate.of(2026,12,6),v[1]);
    }
    @Test void ventanaMesEsElMesCalendario() {
        var v=PlanCliente.ventana("Mes",LocalDate.of(2026,2,10),null,null);
        assertEquals(LocalDate.of(2026,2,1),v[0]); assertEquals(LocalDate.of(2026,2,28),v[1]);
    }
    @Test void ventanaVigenciaUsaLasFechasDeLaMembresia() {
        var v=PlanCliente.ventana("Vigencia",LocalDate.of(2026,12,2),LocalDate.of(2026,11,1),LocalDate.of(2027,1,1));
        assertEquals(LocalDate.of(2026,11,1),v[0]); assertEquals(LocalDate.of(2027,1,1),v[1]);
    }
    @Test void sinMembresiaNoEstaIncluida() {
        var info=planes.info(Optional.empty(),1L);
        assertFalse(info.incluida()); assertEquals("No tiene una membresia activa",info.mensaje());
    }
    @Test void actividadFueraDelPlan() {
        var plan=new PlanCliente.Plan(7L,LocalDate.of(2026,11,1),LocalDate.of(2027,1,1),Map.of());
        assertFalse(planes.info(Optional.of(plan),1L).incluida());
    }
    @Test void restantesDescuentaLasUsadasEnLaSemana() {
        var r=regla(1L,3,"Semana");
        var plan=new PlanCliente.Plan(7L,LocalDate.of(2026,11,1),LocalDate.of(2027,1,1),Map.of(1L,r));
        when(inscripciones.usadasEnPeriodo(7L,1L,LocalDate.of(2026,11,30),LocalDate.of(2026,12,6))).thenReturn(2L);
        var info=planes.info(Optional.of(plan),1L);
        assertTrue(info.incluida()); assertEquals(3,info.limite()); assertEquals(1,info.restantes());
    }
    @Test void sinLimiteNoCuenta() {
        var r=regla(1L,null,null);
        var plan=new PlanCliente.Plan(7L,LocalDate.of(2026,11,1),LocalDate.of(2027,1,1),Map.of(1L,r));
        assertNull(planes.restantes(plan,r));
        verifyNoInteractions(inscripciones);
    }
}
