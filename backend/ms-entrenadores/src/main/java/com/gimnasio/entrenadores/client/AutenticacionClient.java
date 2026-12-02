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
     // Registro: contrato real de ms-autenticacion del 02/12/2026.
     // Edicion y estado: contratos pendientes; deshabilitados por defecto.
     public record CrearUsuario(String nombre,String documento,String correo,String telefono,String rol) {}
     public record UsuarioCreado(Long idUsuario,String correo,String rol) {}
     public record RespuestaCreacion(boolean success,UsuarioCreado data,ErrorRemoto error,MetaRemota meta) {}
     public record ErrorRemoto(String code,String message,java.util.Map<String,String> details) {}
     public record MetaRemota(String timestamp,String apiVersion) {}
     public record EstadoUsuario(CambioEstado.Estado estado,Boolean confirmado) {}
     public Long crear(DatosUsuario d,String rol,String token) {
         if (!crear.equals("/api/usuarios/crear") && !crear.equals("/internal/usuarios/crear"))
             throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Ruta de registro de autenticacion no confirmada");
         try {
             RespuestaCreacion respuesta=http.post().uri(crear).headers(h->h.setBearerAuth(token)).contentType(MediaType.APPLICATION_JSON)
                 .body(new CrearUsuario(d.nombre(),d.documento(),d.correo(),d.telefono(),rol)).retrieve().body(RespuestaCreacion.class);
             UsuarioCreado r=respuesta==null ? null : respuesta.data();
             if(respuesta==null || !respuesta.success() || r==null || r.idUsuario()==null || r.idUsuario()<=0 || !rol.equals(r.rol())) throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Respuesta de autenticacion no valida");
             return r.idUsuario();
         } catch(RestClientException e) { throw traducir(e); }
     }
     public void editar(Long id,DatosUsuario d,String token) {
         exigirRuta(editar,true);
         try { http.put().uri(editar,id).headers(h->h.setBearerAuth(token)).contentType(MediaType.APPLICATION_JSON).body(d).retrieve().toBodilessEntity(); }
         catch(RestClientException e) { throw traducir(e); }
     }
     public void estado(Long id,CambioEstado d,String token) {
         exigirRuta(estado,true);
         try { http.patch().uri(estado,id).headers(h->h.setBearerAuth(token)).contentType(MediaType.APPLICATION_JSON)
             .body(new EstadoUsuario(d.estado(),d.confirmado())).retrieve().toBodilessEntity(); }
         catch(RestClientException e) { throw traducir(e); }
     }
     private void exigirRuta(String ruta,boolean id) {
         if(!ruta.startsWith("/internal/") || ruta.contains("//") || (id && !ruta.contains("{id}")))
             throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Contrato interno con autenticacion pendiente de configurar");
     }
     private ResponseStatusException traducir(RestClientException e) {
         if(e instanceof RestClientResponseException r) {
             int s=r.getStatusCode().value();
             if(s==400 || s==401 || s==403 || s==404 || s==409 || s==422)
                 return new ResponseStatusException(HttpStatus.valueOf(s),"Autenticacion rechazo la operacion");
             return new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Autenticacion devolvio un error");
         }
         return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Autenticacion no disponible; consulte el registro antes de reintentar");
     }
}
