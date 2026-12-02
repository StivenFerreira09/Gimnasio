package com.gimnasio.entrenadores.service;

import com.gimnasio.entrenadores.dto.*;
import com.gimnasio.entrenadores.entity.HorarioEntrenador;
import com.gimnasio.entrenadores.repository.HorarioRepository;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Service
public class HorarioService {
     private final HorarioRepository repo; private final EntrenadorService entrenadores;
     public HorarioService(HorarioRepository repo,EntrenadorService entrenadores){this.repo=repo;this.entrenadores=entrenadores;}
     @Transactional(readOnly=true) public List<BloqueHorario> consultar(Long id){ entrenadores.consultar(id);return leer(id); }
     private List<BloqueHorario> leer(Long id){return repo.findByIdEntrenadorOrderByDiaSemanaAscHoraInicioAsc(id).stream().map(h->new BloqueHorario(h.getDiaSemana(),h.getHoraInicio(),h.getHoraFin())).toList();}
     @Transactional public List<BloqueHorario> definir(Long id,HorarioSolicitud solicitud){
         validar(solicitud.bloques());
         repo.bloquear(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Entrenador no encontrado"));
         // Conserva RN-24 para las programaciones existentes. Coordinacion de bloqueos con actividades pendiente.
         for(var p:repo.programadas(id)) {
             if(solicitud.bloques().stream().noneMatch(b->b.diaSemana().name().equals(p.getDiaSemana()) && !b.horaInicio().isAfter(java.time.LocalTime.parse(p.getHoraInicio())) && !b.horaFin().isBefore(java.time.LocalTime.parse(p.getHoraFin()))))
                 throw new ResponseStatusException(HttpStatus.CONFLICT,"El horario dejaria una actividad programada fuera de disponibilidad");
         }
         repo.borrar(id);
         repo.saveAllAndFlush(solicitud.bloques().stream().map(b->new HorarioEntrenador(id,b.diaSemana(),b.horaInicio(),b.horaFin())).toList());
         return leer(id);
     }
     static void validar(List<BloqueHorario> bloques){
         if(bloques==null || bloques.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Defina al menos un bloque de horario");
         for(var b:bloques) if(b==null || b.diaSemana()==null || b.horaInicio()==null || b.horaFin()==null || !b.horaFin().isAfter(b.horaInicio())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"La hora de fin debe ser posterior a la de inicio");
     }
}
