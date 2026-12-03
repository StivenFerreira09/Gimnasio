package com.gimnasio.actividades.service;

import com.gimnasio.actividades.dto.*;
import com.gimnasio.actividades.entity.*;
import com.gimnasio.actividades.repository.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

// RF-15, RF-16 y RF-19. El idCliente siempre sale del token (sub), nunca del cuerpo (RN-19, RN-36).
@Service
public class InscripcionService {
    private final InscripcionRepository repo;
    private final ProgramacionRepository programaciones;
    private final ProgramacionService programacionService;
    private final PlanCliente planes;

    public InscripcionService(InscripcionRepository repo,ProgramacionRepository programaciones,
            ProgramacionService programacionService,PlanCliente planes) {
        this.repo=repo; this.programaciones=programaciones; this.programacionService=programacionService; this.planes=planes;
    }

    /** RF-15 / CA-15. Bloquea la programacion para no sobrepasar el cupo con inscripciones simultaneas (patron B). */
    @Transactional
    public InscripcionRespuesta inscribir(Long idCliente,Long idProgramacion) {
        Programacion p=programaciones.bloquear(idProgramacion)
            .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Programacion no encontrada"));
        if(p.getEstado()!=Programacion.Estado.Programada)
            throw new ResponseStatusException(HttpStatus.CONFLICT,"La programacion esta cancelada");

        PlanCliente.Plan plan=planes.cargar(idCliente)
            .orElseThrow(()->new ResponseStatusException(HttpStatus.CONFLICT,"No tiene una membresia activa"));
        MembresiaRepository.Regla regla=plan.regla(p.getIdActividad())
            .orElseThrow(()->new ResponseStatusException(HttpStatus.CONFLICT,"La actividad no esta incluida en su membresia"));

        if(repo.activasDelCliente(idCliente,idProgramacion)>0)
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Ya esta inscrito en esta actividad programada");

        Integer restantes=planes.restantes(plan,regla);
        if(restantes!=null && restantes<=0)
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Alcanzo el limite de "+regla.getLimite()+" inscripciones "
                +PlanCliente.describir(regla.getPeriodoLimite()));

        ProgramacionDetalle detalle=programacionService.consultar(idProgramacion);
        if(repo.activasDeProgramacion(idProgramacion)>=detalle.capacidadMaxima())
            throw new ResponseStatusException(HttpStatus.CONFLICT,"No hay cupos disponibles");

        Inscripcion i=repo.saveAndFlush(new Inscripcion(idCliente,idProgramacion,planes.hoy()));
        return respuesta(i,restantes==null?null:restantes-1);
    }

    /** RF-16 / CA-16: solo sus propias inscripciones (RN-19); libera el cupo y deja de contar para el limite. */
    @Transactional
    public InscripcionRespuesta cancelar(Long idCliente,Long idInscripcion) {
        Inscripcion i=repo.findById(idInscripcion)
            .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Inscripcion no encontrada"));
        if(!i.getIdCliente().equals(idCliente))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Solo puede cancelar sus propias inscripciones");
        if(i.getEstado()!=Inscripcion.Estado.Activa)
            throw new ResponseStatusException(HttpStatus.CONFLICT,"La inscripcion ya esta cancelada");
        i.cancelar();
        repo.flush();
        return respuesta(i,null);
    }

    /** RF-19 / CA-19 */
    @Transactional(readOnly=true)
    public ResultadoConsulta<InscripcionRespuesta> mias(Long idCliente) {
        List<InscripcionRespuesta> lista=repo.activasDe(idCliente).stream().map(i->respuesta(i,null)).toList();
        return new ResultadoConsulta<>(lista,lista.isEmpty()?"No tiene inscripciones activas":"Consulta exitosa");
    }

    private InscripcionRespuesta respuesta(Inscripcion i,Integer restantes) {
        return new InscripcionRespuesta(i.getId(),i.getFechaInscripcion(),i.getEstado().name(),
            programacionService.consultar(i.getIdProgramacion()),restantes);
    }
}
