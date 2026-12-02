package com.gimnasio.clientes.service;

import com.gimnasio.clientes.dto.*;
import com.gimnasio.clientes.repository.ClienteRepository;
import com.gimnasio.clientes.client.AutenticacionClient;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Service
public class ClienteService {
     private final ClienteRepository repo;
     private final AutenticacionClient auth;
     public ClienteService(ClienteRepository repo,AutenticacionClient auth) { this.repo=repo;this.auth=auth; }
     private FichaUsuario map(ClienteRepository.Ficha f) { return new FichaUsuario(f.getIdUsuario(),f.getNombre(),f.getDocumento(),f.getCorreo(),f.getTelefono(),f.getEstado()); }
     public ResultadoConsulta<FichaUsuario> listar() {
         List<FichaUsuario> lista=repo.listar().stream().map(this::map).toList();
         return new ResultadoConsulta<>(lista,lista.isEmpty()?"No hay clientes registrados":"Consulta exitosa");
     }
     public FichaUsuario consultar(Long id) { return repo.ficha(id).map(this::map).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Cliente no encontrado")); }
     public FichaUsuario registrar(DatosUsuario d,String token) {
         validarUnicidad(d,null); return consultar(auth.crear(d,"Cliente",token));
     }
     public FichaUsuario editar(Long id,DatosUsuario d,String token) {
         consultar(id); validarUnicidad(d,id); auth.editar(id,d,token); return consultar(id);
     }
     public FichaUsuario estado(Long id,CambioEstado c,String token) {
         consultar(id);
         if(!Boolean.TRUE.equals(c.confirmado())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Debe confirmar el cambio de estado");

         auth.estado(id,c,token); return consultar(id);
     }
     private void validarUnicidad(DatosUsuario d,Long id) {
         if(repo.duplicados(d.correo(),d.documento(),id)>0) throw new ResponseStatusException(HttpStatus.CONFLICT,"El documento o correo ya esta registrado");
     }

     public ResultadoConsulta<FichaUsuario> buscar(String criterio) {
         if(criterio==null || criterio.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Ingrese un nombre o documento");
         List<FichaUsuario> lista=repo.buscar(criterio.trim()).stream().map(this::map).toList();
         return new ResultadoConsulta<>(lista,lista.isEmpty()?"No se encontraron coincidencias":"Consulta exitosa");
     }
}
