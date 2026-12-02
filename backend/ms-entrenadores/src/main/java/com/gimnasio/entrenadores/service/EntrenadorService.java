package com.gimnasio.entrenadores.service;

import com.gimnasio.entrenadores.dto.*;
import com.gimnasio.entrenadores.repository.EntrenadorRepository;
import com.gimnasio.entrenadores.client.AutenticacionClient;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Service
public class EntrenadorService {
     private final EntrenadorRepository repo;
     private final AutenticacionClient auth;
     public EntrenadorService(EntrenadorRepository repo,AutenticacionClient auth) { this.repo=repo;this.auth=auth; }
     private FichaUsuario map(EntrenadorRepository.Ficha f) { return new FichaUsuario(f.getIdUsuario(),f.getNombre(),f.getDocumento(),f.getCorreo(),f.getTelefono(),f.getEstado()); }
     public ResultadoConsulta<FichaUsuario> listar() {
         List<FichaUsuario> lista=repo.listar().stream().map(this::map).toList();
         return new ResultadoConsulta<>(lista,lista.isEmpty()?"No hay entrenadores registrados":"Consulta exitosa");
     }
     public FichaUsuario consultar(Long id) { return repo.ficha(id).map(this::map).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Entrenador no encontrado")); }
     public FichaUsuario registrar(DatosUsuario d,String token) {
         validarUnicidad(d,null); return consultar(auth.crear(d,"Entrenador",token));
     }
     public FichaUsuario editar(Long id,DatosUsuario d,String token) {
         consultar(id); validarUnicidad(d,id); auth.editar(id,d,token); return consultar(id);
     }
     public FichaUsuario estado(Long id,CambioEstado c,String token) {
         consultar(id);
         if(!Boolean.TRUE.equals(c.confirmado())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Debe confirmar el cambio de estado");
         if(c.estado()==CambioEstado.Estado.Inactivo && repo.programadas(id)>0) throw new ResponseStatusException(HttpStatus.CONFLICT,"Reasigne primero las actividades programadas del entrenador");
         auth.estado(id,c,token); return consultar(id);
     }
     private void validarUnicidad(DatosUsuario d,Long id) {
         if(repo.duplicados(d.correo(),d.documento(),id)>0) throw new ResponseStatusException(HttpStatus.CONFLICT,"El documento o correo ya esta registrado");
     }

     public EntrenadorAsignado asignado(Long id) {
         return repo.asignado(id).map(a->new EntrenadorAsignado(a.getIdProgramacion(),a.getIdEntrenador(),a.getNombre())).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Programacion no encontrada"));
     }
}
