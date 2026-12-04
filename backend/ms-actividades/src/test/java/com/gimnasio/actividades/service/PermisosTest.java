package com.gimnasio.actividades.service;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class PermisosTest {
     private final Permisos permisos=new Permisos("rol","permisos","sub");
     private Jwt token(String rol,String permiso) { return Jwt.withTokenValue("test").header("alg","HS256").claim("rol",rol).claim("permisos",List.of(permiso)).subject("7").build(); }
     @Test void autorizado() { assertDoesNotThrow(()->permisos.exigir(token("Administrador","PROGRAMACION_CONSULTAR"),"PROGRAMACION_CONSULTAR","Administrador")); }
     @Test void sinPermiso() { assertEquals(403,assertThrows(ResponseStatusException.class,()->permisos.exigir(token("Administrador","OTRO"),"PROGRAMACION_CONSULTAR","Administrador")).getStatusCode().value()); }
     @Test void rolIncorrecto() { assertThrows(ResponseStatusException.class,()->permisos.exigir(token("Cliente","PROGRAMACION_CONSULTAR"),"PROGRAMACION_CONSULTAR","Administrador")); }
     @Test void propiedad() { assertTrue(permisos.esPropio(token("Entrenador","X"),7L)); assertFalse(permisos.esPropio(token("Entrenador","X"),8L)); }
}
