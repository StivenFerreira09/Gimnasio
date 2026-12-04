package com.gimnasio.actividades.service;

import com.gimnasio.actividades.dto.*;
import com.gimnasio.actividades.entity.*;
import com.gimnasio.actividades.repository.*;
import java.time.LocalTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ProgramacionServiceTest {
    private final ProgramacionRepository repo=mock(ProgramacionRepository.class);
    private final ActividadRepository actividades=mock(ActividadRepository.class);
    private final EspacioRepository espacios=mock(EspacioRepository.class);
    private final InscripcionRepository inscripciones=mock(InscripcionRepository.class);
    private final ProgramacionService servicio=new ProgramacionService(repo,actividades,espacios,inscripciones,mock(PlanCliente.class));

    private final ProgramacionSolicitud solicitud=new ProgramacionSolicitud(1L,2L,3L,DiaSemana.Lunes,LocalTime.of(8,0),LocalTime.of(9,0));

    private int estado(Runnable r) { return assertThrows(ResponseStatusException.class,r::run).getStatusCode().value(); }

    private void actividadYEspacioValidos() {
        when(actividades.findById(1L)).thenReturn(Optional.of(new Actividad("Yoga","Clase",20)));
        when(espacios.bloquear(2L)).thenReturn(Optional.of(new Espacio("Salon",25)));
    }

    @Test void horaFinAnteriorSeRechaza() {
        var mala=new ProgramacionSolicitud(1L,2L,3L,DiaSemana.Lunes,LocalTime.of(9,0),LocalTime.of(8,0));
        assertEquals(400,estado(()->servicio.crear(mala)));
        verifyNoInteractions(actividades);
    }
    @Test void actividadInactivaNoSeProgramaRN55() {
        var a=new Actividad("Yoga","Clase",20); a.setEstado(Actividad.Estado.Inactiva);
        when(actividades.findById(1L)).thenReturn(Optional.of(a));
        assertEquals(409,estado(()->servicio.crear(solicitud)));
    }
    @Test void cruceEnElEspacioRN14() {
        actividadYEspacioValidos();
        when(repo.crucesEspacio(eq(2L),eq("Lunes"),any(),any(),isNull())).thenReturn(1L);
        assertEquals(409,estado(()->servicio.crear(solicitud)));
        verify(repo,never()).saveAndFlush(any());
    }
    @Test void entrenadorInactivoRN15() {
        actividadYEspacioValidos();
        when(repo.estadoEntrenador(3L)).thenReturn(Optional.of("Inactivo"));
        assertEquals(409,estado(()->servicio.crear(solicitud)));
        verify(repo,never()).saveAndFlush(any());
    }
    @Test void entrenadorInexistenteRN22() {
        actividadYEspacioValidos();
        when(repo.estadoEntrenador(3L)).thenReturn(Optional.empty());
        assertEquals(404,estado(()->servicio.crear(solicitud)));
    }
    @Test void entrenadorConCruceRN16() {
        actividadYEspacioValidos();
        when(repo.estadoEntrenador(3L)).thenReturn(Optional.of("Activo"));
        when(repo.crucesEntrenador(eq(3L),eq("Lunes"),any(),any(),isNull())).thenReturn(1L);
        assertEquals(409,estado(()->servicio.crear(solicitud)));
    }
    @Test void fueraDelHorarioFijoRN24() {
        actividadYEspacioValidos();
        when(repo.estadoEntrenador(3L)).thenReturn(Optional.of("Activo"));
        when(repo.bloquesQueContienen(3L,"Lunes",LocalTime.of(8,0),LocalTime.of(9,0))).thenReturn(0L);
        assertEquals(409,estado(()->servicio.crear(solicitud)));
        verify(repo,never()).saveAndFlush(any());
    }
    @Test void reasignarExcluyeLaPropiaProgramacion() {
        var p=spy(new Programacion(1L,2L,3L,DiaSemana.Lunes,LocalTime.of(8,0),LocalTime.of(9,0)));
        when(p.getId()).thenReturn(10L);
        when(repo.bloquear(10L)).thenReturn(Optional.of(p));
        when(repo.estadoEntrenador(4L)).thenReturn(Optional.of("Activo"));
        when(repo.bloquesQueContienen(4L,"Lunes",LocalTime.of(8,0),LocalTime.of(9,0))).thenReturn(1L);
        when(repo.detalle(10L)).thenReturn(Optional.empty());
        assertEquals(404,estado(()->servicio.asignarEntrenador(10L,4L))); // solo falta el detalle del mock
        verify(repo).crucesEntrenador(4L,"Lunes",LocalTime.of(8,0),LocalTime.of(9,0),10L);
        assertEquals(4L,p.getIdEntrenador());
    }
    @Test void cancelarSinConfirmar() {
        assertEquals(400,estado(()->servicio.cancelar(10L,new Confirmacion(false))));
        verifyNoInteractions(inscripciones);
    }
    @Test void cancelarYaCancelada() {
        var p=new Programacion(1L,2L,3L,DiaSemana.Lunes,LocalTime.of(8,0),LocalTime.of(9,0)); p.cancelar();
        when(repo.bloquear(10L)).thenReturn(Optional.of(p));
        assertEquals(409,estado(()->servicio.cancelar(10L,new Confirmacion(true))));
        verifyNoInteractions(inscripciones);
    }
    @Test void cupoEsCapacidadMenosActivasRN45() {
        var d=mock(ProgramacionRepository.Detalle.class);
        when(d.getDiaSemana()).thenReturn("Martes"); when(d.getHoraInicio()).thenReturn("07:00:00"); when(d.getHoraFin()).thenReturn("08:00:00");
        when(d.getCapacidadMaxima()).thenReturn(20); when(d.getInscritos()).thenReturn(18L);
        assertEquals(2,ProgramacionService.map(d).cupoDisponible());
    }
}
