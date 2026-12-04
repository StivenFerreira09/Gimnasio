package com.gimnasio.actividades.service;

import java.util.Collection;
import java.util.Arrays;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Component
public class Permisos {
     private final String rol, permisos;
     public Permisos(@Value("${jwt.rol-claim}") String rol,@Value("${jwt.permisos-claim}") String permisos,@Value("${jwt.id-claim}") String id) { this.rol=rol; this.permisos=permisos; if (!"sub".equals(id)) throw new IllegalArgumentException("El identificador JWT debe ser sub"); }
     public void exigir(Jwt jwt,String permiso,String... roles) {
         if(jwt==null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Autenticacion requerida");
         Object lista=jwt.getClaims().get(permisos);
         if(!(lista instanceof Collection<?> c) || !c.contains(permiso) || !Arrays.asList(roles).contains(jwt.getClaims().get(rol)))
             throw new ResponseStatusException(HttpStatus.FORBIDDEN,"No tiene permiso para esta operacion");
     }
     public boolean esPropio(Jwt jwt,Long usuario) {
         return jwt!=null && usuario.toString().equals(jwt.getSubject());
     }
     public boolean esRol(Jwt jwt,String valor) { return jwt!=null && valor.equals(jwt.getClaims().get(rol)); }
     // id del usuario autenticado (claim sub): las reglas de "solo lo suyo" (RN-19, RN-25, RN-36, RN-37) lo usan.
     public Long idUsuario(Jwt jwt) {
         try { return Long.valueOf(jwt.getSubject()); }
         catch(RuntimeException e) { throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Token sin identificador de usuario valido"); }
     }
}
