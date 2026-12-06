package com.gimnasio.entrenadores.client;

import com.gimnasio.entrenadores.dto.*;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.http.*;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import java.net.http.HttpClient;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;
@Component
public class AutenticacionClient {
     private final RestClient http;
     private final String crear,editar,estado;
     public AutenticacionClient(@Value("${autenticacion.url}") String url,@Value("${autenticacion.crear-ruta}") String crear,
         @Value("${autenticacion.editar-ruta}") String editar,@Value("${autenticacion.estado-ruta}") String estado) {
         var factory=new JdkClientHttpRequestFactory(HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build()); factory.setReadTimeout(Duration.ofSeconds(10));
         this.http=RestClient.builder().baseUrl(url).requestFactory(factory).build();
         this.crear=crear; this.editar=editar; this.estado=estado;
     }
     // Contrato de UsuarioInternoController en ms-autenticacion.
     public record CrearUsuario(String nombre,String documento,String correo,String telefono,String rol) {}
     public record UsuarioCreado(Long idUsuario,String correo,String rol) {}
     public record RespuestaCreacion(boolean success,UsuarioCreado data,ErrorRemoto error,MetaRemota meta) {}
     public record ErrorRemoto(String code,String message,java.util.Map<String,String> details) {}
     public record MetaRemota(String timestamp,String apiVersion) {}
     public record EstadoUsuario(CambioEstado.Estado estado) {}
     public record UsuarioActualizado(Long idUsuario,String nombre,String documento,String correo,String telefono,String rol,CambioEstado.Estado estado) {}
     public record RespuestaActualizacion(boolean success,UsuarioActualizado data,ErrorRemoto error,MetaRemota meta) {}
     private static final String ROL = "Entrenador";
     public Long crear(DatosUsuario d,String rol,String token) {
         if (!crear.equals("/internal/usuarios/crear"))
             throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Ruta interna de registro de autenticacion no valida");
         try {
             RespuestaCreacion respuesta=http.post().uri(crear).headers(h->h.setBearerAuth(token)).contentType(MediaType.APPLICATION_JSON)
                 .body(new CrearUsuario(d.nombre(),d.documento(),d.correo(),d.telefono(),rol)).retrieve().body(RespuestaCreacion.class);
             UsuarioCreado r=respuesta==null ? null : respuesta.data();
             if(respuesta==null || !respuesta.success() || r==null || r.idUsuario()==null || r.idUsuario()<=0 || !rol.equals(r.rol())) throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Respuesta de autenticacion no valida");
             return r.idUsuario();
         } catch(RestClientException e) { throw traducir(e); }
     }
     public void editar(Long id,DatosUsuario d,String token) {
         exigirRuta(editar,"/internal/usuarios/{id}");
         try {
             RespuestaActualizacion respuesta=http.put().uri(editar,id).headers(h->h.setBearerAuth(token)).contentType(MediaType.APPLICATION_JSON)
                 .body(d).retrieve().body(RespuestaActualizacion.class);
             validarActualizacion(respuesta,id,null);
         } catch(RestClientException e) { throw traducir(e); }
     }
     public void estado(Long id,CambioEstado d,String token) {
         exigirRuta(estado,"/internal/usuarios/{id}/estado");
         // La confirmacion es una regla de este microservicio, no del contrato remoto.
         try {
             RespuestaActualizacion respuesta=http.patch().uri(estado,id).headers(h->h.setBearerAuth(token)).contentType(MediaType.APPLICATION_JSON)
                 .body(new EstadoUsuario(d.estado())).retrieve().body(RespuestaActualizacion.class);
             validarActualizacion(respuesta,id,d.estado());
         } catch(RestClientException e) { throw traducir(e); }
     }
     private void validarActualizacion(RespuestaActualizacion respuesta,Long id,CambioEstado.Estado estadoEsperado) {
         UsuarioActualizado usuario=respuesta==null ? null : respuesta.data();
         if(respuesta==null || !respuesta.success() || usuario==null || !id.equals(usuario.idUsuario()) || !ROL.equals(usuario.rol())
             || (estadoEsperado!=null && estadoEsperado!=usuario.estado()))
             throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Respuesta de autenticacion no valida");
     }
     private void exigirRuta(String ruta,String esperada) {
         if(!esperada.equals(ruta))
             throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Ruta interna de autenticacion no valida");
     }
     private ResponseStatusException traducir(RestClientException e) {
         if(e instanceof RestClientResponseException r) {
             int s=r.getStatusCode().value();
             if(s==400 || s==401 || s==403 || s==404 || s==409 || s==422)
                 return new ResponseStatusException(HttpStatus.valueOf(s),"Autenticacion rechazo la operacion");
             return new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Autenticacion devolvio un error");
         }
         if(e instanceof ResourceAccessException)
             return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Autenticacion no disponible; consulte el registro antes de reintentar");
         return new ResponseStatusException(HttpStatus.BAD_GATEWAY,"No se pudo interpretar la respuesta de autenticacion");
     }
}
