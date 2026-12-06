package com.gimnasio.entrenadores.client;

import com.gimnasio.entrenadores.dto.CambioEstado;
import com.gimnasio.entrenadores.dto.DatosUsuario;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

class AutenticacionClientTest {
    private static final String ROL = "Entrenador";
    private static final String TOKEN = "token-de-prueba";
    private static final DatosUsuario DATOS = new DatosUsuario("Prueba","123","prueba@example.test",null);
    private static final String META = ",\"error\":null,\"meta\":{\"timestamp\":\"2026-12-03T12:00:00Z\",\"apiVersion\":\"v1.0\"}}";

    @Test void registroUsaContratoDeAna() throws Exception {
        probar("/internal/usuarios/crear",201,
            "{\"success\":true,\"data\":{\"idUsuario\":15,\"correo\":\"prueba@example.test\",\"rol\":\""+ROL+"\"}"+META,
            (client,recibido,autorizacion)->{
                assertEquals(15L,client.crear(DATOS,ROL,TOKEN));
                assertTrue(recibido.get().startsWith("POST /internal/usuarios/crear "));
                assertTrue(recibido.get().contains("\"rol\":\""+ROL+"\""));
                assertFalse(recibido.get().contains("contrasena"));
                assertEquals("Bearer "+TOKEN,autorizacion.get());
            });
    }

    @Test void edicionUsaContratoDeAna() throws Exception {
        probar("/internal/usuarios/15",200,respuestaUsuario(true,15,ROL,"Activo"),
            (client,recibido,autorizacion)->{
                client.editar(15L,DATOS,TOKEN);
                assertTrue(recibido.get().startsWith("PUT /internal/usuarios/15 "));
                assertTrue(recibido.get().contains("\"nombre\":\"Prueba\""));
                assertTrue(recibido.get().contains("\"documento\":\"123\""));
                assertTrue(recibido.get().contains("\"correo\":\"prueba@example.test\""));
                assertFalse(recibido.get().contains("\"rol\""));
                assertEquals("Bearer "+TOKEN,autorizacion.get());
            });
    }

    @Test void estadoEnviaSoloEstadoSinConfirmado() throws Exception {
        probar("/internal/usuarios/15/estado",200,respuestaUsuario(true,15,ROL,"Inactivo"),
            (client,recibido,autorizacion)->{
                client.estado(15L,new CambioEstado(CambioEstado.Estado.Inactivo,true),TOKEN);
                assertEquals("PATCH /internal/usuarios/15/estado {\"estado\":\"Inactivo\"}",recibido.get());
                assertEquals("Bearer "+TOKEN,autorizacion.get());
            });
    }

    @Test void respuestaFallidaNoSeAceptaComoExito() throws Exception {
        probar("/internal/usuarios/15",200,respuestaUsuario(false,15,ROL,"Activo"),
            (client,r,a)->assertEquals(502,assertThrows(ResponseStatusException.class,
                ()->client.editar(15L,DATOS,TOKEN)).getStatusCode().value()));
    }

    @Test void respuestaConOtroUsuarioSeRechaza() throws Exception {
        probar("/internal/usuarios/15",200,respuestaUsuario(true,16,ROL,"Activo"),
            (client,r,a)->assertEquals(502,assertThrows(ResponseStatusException.class,
                ()->client.editar(15L,DATOS,TOKEN)).getStatusCode().value()));
    }

    @Test void conflictoDeAutenticacionSePropaga() throws Exception {
        probar("/internal/usuarios/15",409,"{}",
            (client,r,a)->assertEquals(409,assertThrows(ResponseStatusException.class,
                ()->client.editar(15L,DATOS,TOKEN)).getStatusCode().value()));
    }

    private static String respuestaUsuario(boolean success,long id,String rol,String estado) {
        return "{\"success\":"+success+",\"data\":{\"idUsuario\":"+id+",\"nombre\":\"Prueba\",\"documento\":\"123\","
            +"\"correo\":\"prueba@example.test\",\"telefono\":null,\"rol\":\""+rol+"\",\"estado\":\""+estado+"\"}"+META;
    }

    private interface Verificar {
        void ejecutar(AutenticacionClient client,AtomicReference<String> recibido,AtomicReference<String> autorizacion);
    }

    private void probar(String ruta,int codigo,String respuesta,Verificar verificar) throws Exception {
        var server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        var recibido=new AtomicReference<String>();
        var autorizacion=new AtomicReference<String>();
        server.createContext(ruta,exchange->{
            recibido.set(exchange.getRequestMethod()+" "+exchange.getRequestURI().getPath()+" "
                +new String(exchange.getRequestBody().readAllBytes(),StandardCharsets.UTF_8));
            autorizacion.set(exchange.getRequestHeaders().getFirst("Authorization"));
            byte[] json=respuesta.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type","application/json");
            exchange.sendResponseHeaders(codigo,json.length);
            try(var body=exchange.getResponseBody()){body.write(json);}
        });
        server.start();
        try {
            var client=new AutenticacionClient("http://127.0.0.1:"+server.getAddress().getPort(),
                "/internal/usuarios/crear","/internal/usuarios/{id}","/internal/usuarios/{id}/estado");
            verificar.ejecutar(client,recibido,autorizacion);
        } finally {server.stop(0);}
    }
}
