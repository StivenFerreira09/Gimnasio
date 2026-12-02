package com.gimnasio.entrenadores.client;

import com.gimnasio.entrenadores.dto.DatosUsuario;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

class AutenticacionClientTest {
    @Test void registroUsaContratoDeAna() throws Exception {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        var recibido = new AtomicReference<String>();
        var autorizacion = new AtomicReference<String>();
        server.createContext("/api/usuarios/crear", exchange -> {
            recibido.set(exchange.getRequestMethod()+" "+new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            autorizacion.set(exchange.getRequestHeaders().getFirst("Authorization"));
            byte[] json = "{\"success\":true,\"data\":{\"idUsuario\":15,\"correo\":\"prueba@example.test\",\"rol\":\"Entrenador\"},\"error\":null,\"meta\":{\"timestamp\":\"2026-12-02T12:00:00Z\",\"apiVersion\":\"v1.0\"}}".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(201, json.length);
            try(var body=exchange.getResponseBody()) { body.write(json); }
        });
        server.start();
        try {
            var client=new AutenticacionClient("http://127.0.0.1:"+server.getAddress().getPort(),"/api/usuarios/crear","", "");
            var datos=new DatosUsuario("Prueba","123","prueba@example.test",null);
            assertEquals(15L,client.crear(datos,"Entrenador","token-de-prueba"));
            assertTrue(recibido.get().startsWith("POST "));
            assertTrue(recibido.get().contains("\"rol\":\"Entrenador\""));
            assertFalse(recibido.get().contains("contrasena"));
            assertEquals("Bearer token-de-prueba",autorizacion.get());
            assertEquals(503,assertThrows(ResponseStatusException.class,()->client.editar(15L,datos,"test")).getStatusCode().value());
        } finally { server.stop(0); }
    }
}
