package com.gimnasio.actividades.service;

import com.gimnasio.actividades.dto.*;
import com.gimnasio.actividades.entity.*;
import com.gimnasio.actividades.repository.*;
import java.time.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

// RF-12, RF-13, RF-14, RF-17, RF-18 y RF-33.
@Service
public class ProgramacionService {
    private final ProgramacionRepository repo;
    private final ActividadRepository actividades;
    private final EspacioRepository espacios;
    private final InscripcionRepository inscripciones;
    private final PlanCliente planes;

    public ProgramacionService(ProgramacionRepository repo,ActividadRepository actividades,EspacioRepository espacios,
            InscripcionRepository inscripciones,PlanCliente planes) {
        this.repo=repo; this.actividades=actividades; this.espacios=espacios; this.inscripciones=inscripciones; this.planes=planes;
    }

    /**
     * RF-14 / CA-14: programaciones no canceladas con cupo libre y entrenador.
     * Si consulta un Cliente (idCliente no nulo) se agrega si esta incluida en su plan y cuantas le quedan.
     */
    @Transactional(readOnly=true)
    public ResultadoConsulta<ProgramacionDetalle> listar(Long idCliente) {
        List<ProgramacionDetalle> lista=repo.programadas().stream().map(ProgramacionService::map).toList();
        if(idCliente!=null) {
            Optional<PlanCliente.Plan> plan=planes.cargar(idCliente);
            Map<Long,InfoMembresia> porActividad=new HashMap<>();
            lista=lista.stream().map(p->p.conMembresia(porActividad.computeIfAbsent(p.idActividad(),a->planes.info(plan,a)))).toList();
        }
        return new ResultadoConsulta<>(lista,lista.isEmpty()?"No hay actividades programadas":"Consulta exitosa");
    }

    @Transactional(readOnly=true)
    public ProgramacionDetalle consultar(Long id) {
        return repo.detalle(id).map(ProgramacionService::map)
            .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Programacion no encontrada"));
    }

    /** RF-12 / CA-12: si alguna validacion falla se informa el motivo y no se guarda. */
    @Transactional
    public ProgramacionDetalle crear(ProgramacionSolicitud s) {
        validarHoras(s.horaInicio(),s.horaFin());
        Actividad actividad=actividades.findById(s.idActividad())
            .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Actividad no encontrada"));
        if(actividad.getEstado()!=Actividad.Estado.Activa)
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Solo se pueden programar actividades activas");
        espacios.bloquear(s.idEspacio()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Espacio no encontrado"));
        String dia=s.diaSemana().name();
        if(repo.crucesEspacio(s.idEspacio(),dia,s.horaInicio(),s.horaFin(),null)>0)
            throw new ResponseStatusException(HttpStatus.CONFLICT,"El espacio ya tiene una actividad programada en ese horario");
        validarEntrenador(s.idEntrenador(),s.diaSemana(),s.horaInicio(),s.horaFin(),null);
        Programacion p=repo.saveAndFlush(new Programacion(s.idActividad(),s.idEspacio(),s.idEntrenador(),s.diaSemana(),s.horaInicio(),s.horaFin()));
        return consultar(p.getId());
    }

    /** RF-13 / CA-13: asignar o cambiar el entrenador de una programacion. */
    @Transactional
    public ProgramacionDetalle asignarEntrenador(Long id,Long idEntrenador) {
        Programacion p=bloquearProgramada(id);
        validarEntrenador(idEntrenador,p.getDiaSemana(),p.getHoraInicio(),p.getHoraFin(),p.getId());
        p.setIdEntrenador(idEntrenador);
        repo.flush();
        return consultar(id);
    }

    /** RF-33 / CA-33 y RN-43: cancela la programacion y sus inscripciones activas en una sola transaccion. */
    @Transactional
    public ProgramacionCancelada cancelar(Long id,Confirmacion c) {
        if(!Boolean.TRUE.equals(c.confirmado())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Debe confirmar la cancelacion");
        Programacion p=bloquearProgramada(id);
        p.cancelar();
        int canceladas=inscripciones.cancelarDeProgramacion(id);
        return new ProgramacionCancelada(consultar(id),canceladas);
    }

    /** RF-17 / CA-17: nombres de los inscritos y total de cupos ocupados. */
    @Transactional(readOnly=true)
    public InscritosProgramacion inscritos(Long id) {
        ProgramacionDetalle p=consultar(id);
        List<Inscrito> lista=inscripciones.inscritos(id).stream()
            .map(i->new Inscrito(i.getIdInscripcion(),i.getIdCliente(),i.getNombre(),i.getDocumento(),LocalDate.parse(i.getFechaInscripcion())))
            .toList();
        return new InscritosProgramacion(id,p.capacidadMaxima(),lista.size(),lista);
    }

    /** RF-18 / CA-18 y RN-25: solo las programaciones del entrenador autenticado. */
    @Transactional(readOnly=true)
    public ResultadoConsulta<ProgramacionDetalle> agenda(Long idEntrenador) {
        List<ProgramacionDetalle> lista=repo.agenda(idEntrenador).stream().map(ProgramacionService::map).toList();
        return new ResultadoConsulta<>(lista,lista.isEmpty()?"No tiene actividades asignadas":"Consulta exitosa");
    }

    private Programacion bloquearProgramada(Long id) {
        Programacion p=repo.bloquear(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Programacion no encontrada"));
        if(p.getEstado()==Programacion.Estado.Cancelada)
            throw new ResponseStatusException(HttpStatus.CONFLICT,"La programacion esta cancelada");
        return p;
    }

    /** RN-15, RN-16, RN-22 y RN-24. excluir: la propia programacion cuando se reasigna. */
    void validarEntrenador(Long idEntrenador,DiaSemana dia,LocalTime inicio,LocalTime fin,Long excluir) {
        String estado=repo.estadoEntrenador(idEntrenador)
            .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Entrenador no encontrado"));
        if(!"Activo".equals(estado))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"El entrenador esta inactivo");
        if(repo.crucesEntrenador(idEntrenador,dia.name(),inicio,fin,excluir)>0)
            throw new ResponseStatusException(HttpStatus.CONFLICT,"El entrenador ya tiene otra actividad en ese horario");
        if(repo.bloquesQueContienen(idEntrenador,dia.name(),inicio,fin)==0)
            throw new ResponseStatusException(HttpStatus.CONFLICT,"El horario esta fuera del horario fijo del entrenador");
    }

    static void validarHoras(LocalTime inicio,LocalTime fin) {
        if(!fin.isAfter(inicio)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"La hora de fin debe ser posterior a la de inicio");
    }

    /** RN-45: cupo = capacidad maxima de la actividad - inscripciones activas. */
    static ProgramacionDetalle map(ProgramacionRepository.Detalle d) {
        int cupo=(int)Math.max(0,d.getCapacidadMaxima()-d.getInscritos());
        return new ProgramacionDetalle(d.getIdProgramacion(),d.getIdActividad(),d.getActividad(),DiaSemana.valueOf(d.getDiaSemana()),
            LocalTime.parse(d.getHoraInicio()),LocalTime.parse(d.getHoraFin()),d.getIdEspacio(),d.getEspacio(),
            d.getIdEntrenador(),d.getEntrenador(),d.getEstado(),d.getCapacidadMaxima(),cupo,null);
    }
}
