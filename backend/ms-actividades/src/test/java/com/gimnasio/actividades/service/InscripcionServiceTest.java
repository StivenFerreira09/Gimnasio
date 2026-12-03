package com.gimnasio.actividades.service;

import com.gimnasio.actividades.dto.*;
import com.gimnasio.actividades.entity.*;
import com.gimnasio.actividades.repository.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class InscripcionServiceTest {
    private final InscripcionRepository repo=mock(InscripcionRepository.class);
    private final ProgramacionRepository programaciones=mock(ProgramacionRepository.class);
    private final ProgramacionService programacionService=mock(ProgramacionService.class);
    private final PlanCliente planes=mock(PlanCliente.class);
    private final InscripcionService servicio=new InscripcionService(repo,programaciones,programacionService,planes);

    private static final long CLIENTE=7L, PROGRAMACION=10L, ACTIVIDAD=1L;
    private final MembresiaRepository.Regla regla=PlanClienteTest.regla(ACTIVIDAD,3,"Semana");
    private final PlanCliente.Plan plan=new PlanCliente.Plan(CLIENTE,LocalDate.of(2026,11,1),LocalDate.of(2027,1,1),Map.of(ACTIVIDAD,regla));
    private final ProgramacionDetalle detalle=new ProgramacionDetalle(PROGRAMACION,ACTIVIDAD,"Yoga",DiaSemana.Lunes,
        LocalTime.of(8,0),LocalTime.of(9,0),2L,"Salon",3L,"Entrenador",
        "Programada",20,5,null);

    private int estado(Runnable r) { return assertThrows(ResponseStatusException.class,r::run).getStatusCode().value(); }

    @BeforeEach void programacionValida() {
        when(programaciones.bloquear(PROGRAMACION)).thenReturn(Optional.of(new Programacion(ACTIVIDAD,2L,3L,DiaSemana.Lunes,LocalTime.of(8,0),LocalTime.of(9,0))));
        when(planes.hoy()).thenReturn(LocalDate.of(2026,12,2));
        when(programacionService.consultar(PROGRAMACION)).thenReturn(detalle);
    }

    @Test void programacionCancelada() {
        var p=new Programacion(ACTIVIDAD,2L,3L,DiaSemana.Lunes,LocalTime.of(8,0),LocalTime.of(9,0)); p.cancelar();
        when(programaciones.bloquear(PROGRAMACION)).thenReturn(Optional.of(p));
        assertEquals(409,estado(()->servicio.inscribir(CLIENTE,PROGRAMACION)));
    }
    @Test void sinMembresiaActivaRN21() {
        when(planes.cargar(CLIENTE)).thenReturn(Optional.empty());
        assertEquals(409,estado(()->servicio.inscribir(CLIENTE,PROGRAMACION)));
        verify(repo,never()).saveAndFlush(any());
    }
    @Test void actividadNoIncluidaEnElPlanRN21() {
        when(planes.cargar(CLIENTE)).thenReturn(Optional.of(new PlanCliente.Plan(CLIENTE,plan.inicio(),plan.vencimiento(),Map.of())));
        assertEquals(409,estado(()->servicio.inscribir(CLIENTE,PROGRAMACION)));
    }
    @Test void yaInscritoRN42() {
        when(planes.cargar(CLIENTE)).thenReturn(Optional.of(plan));
        when(repo.activasDelCliente(CLIENTE,PROGRAMACION)).thenReturn(1L);
        assertEquals(409,estado(()->servicio.inscribir(CLIENTE,PROGRAMACION)));
    }
    @Test void limiteAgotadoRN40() {
        when(planes.cargar(CLIENTE)).thenReturn(Optional.of(plan));
        when(planes.restantes(plan,regla)).thenReturn(0);
        var e=assertThrows(ResponseStatusException.class,()->servicio.inscribir(CLIENTE,PROGRAMACION));
        assertEquals(409,e.getStatusCode().value());
        assertTrue(e.getReason().contains("limite de 3"));
    }
    @Test void sinCupoRN17() {
        when(planes.cargar(CLIENTE)).thenReturn(Optional.of(plan));
        when(planes.restantes(plan,regla)).thenReturn(2);
        when(repo.activasDeProgramacion(PROGRAMACION)).thenReturn(20L);
        assertEquals(409,estado(()->servicio.inscribir(CLIENTE,PROGRAMACION)));
        verify(repo,never()).saveAndFlush(any());
    }
    @Test void inscripcionExitosaInformaRestantesRN41() {
        when(planes.cargar(CLIENTE)).thenReturn(Optional.of(plan));
        when(planes.restantes(plan,regla)).thenReturn(2);
        when(repo.activasDeProgramacion(PROGRAMACION)).thenReturn(15L);
        when(repo.saveAndFlush(any())).thenAnswer(i->i.getArgument(0));
        var r=servicio.inscribir(CLIENTE,PROGRAMACION);
        assertEquals(1,r.restantes());
        assertEquals("Activa",r.estado());
        assertEquals(LocalDate.of(2026,12,2),r.fechaInscripcion());
    }
    @Test void noPuedeCancelarInscripcionAjenaRN19() {
        when(repo.findById(5L)).thenReturn(Optional.of(new Inscripcion(99L,PROGRAMACION,LocalDate.of(2026,12,1))));
        assertEquals(403,estado(()->servicio.cancelar(CLIENTE,5L)));
    }
    @Test void cancelarLiberaElCupoRN20() {
        var i=new Inscripcion(CLIENTE,PROGRAMACION,LocalDate.of(2026,12,1));
        when(repo.findById(5L)).thenReturn(Optional.of(i));
        assertEquals("Cancelada",servicio.cancelar(CLIENTE,5L).estado());
        assertEquals(Inscripcion.Estado.Cancelada,i.getEstado());
    }
    @Test void noSeCancelaDosVeces() {
        var i=new Inscripcion(CLIENTE,PROGRAMACION,LocalDate.of(2026,12,1)); i.cancelar();
        when(repo.findById(5L)).thenReturn(Optional.of(i));
        assertEquals(409,estado(()->servicio.cancelar(CLIENTE,5L)));
    }
}
