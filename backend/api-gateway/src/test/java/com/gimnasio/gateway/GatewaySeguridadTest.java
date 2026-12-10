package com.gimnasio.gateway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.sun.net.httpserver.HttpServer;

// Pruebas del gateway (TEST-08): se levanta el gateway en un puerto al azar y, en lugar de los
// microservicios, un servidor HTTP falso que guarda la última petición que recibe.
// Así se comprueba lo que hace el gateway sin encender MySQL ni los demás servicios:
// - rutas públicas y protegidas, y el prefijo que se quita antes de reenviar
// - token ausente, con otra firma o vencido (401)
// - endpoints /internal/ bloqueados (403)
// - CORS para el frontend
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "jwt.secret=" + GatewaySeguridadTest.CLAVE,
        "cors.origenes-permitidos=http://localhost:5173" })
class GatewaySeguridadTest {

    // Claves solo para las pruebas (mínimo 32 caracteres): no son las del .env
    static final String CLAVE = "clave-de-prueba-del-gateway-de-32-caracteres";
    static final String OTRA_CLAVE = "otra-clave-que-no-es-la-del-gateway-32-caracteres";

    // Datos de la última petición que llegó al servicio falso
    static final AtomicReference<String> rutaRecibida = new AtomicReference<>();
    static final AtomicReference<String> autorizacionRecibida = new AtomicReference<>();

    // Servicio falso: responde 200 a cualquier ruta y guarda qué le llegó
    static final HttpServer servicioFalso = crearServicioFalso();

    // Todas las rutas del gateway apuntan al servicio falso
    @DynamicPropertySource
    static void rutasAlServicioFalso(DynamicPropertyRegistry registro) {
        String url = "http://localhost:" + servicioFalso.getAddress().getPort();
        for (String variable : List.of("AUTENTICACION_URL", "CLIENTES_URL", "MEMBRESIAS_URL",
                "ACTIVIDADES_URL", "ENTRENADORES_URL", "PANEL_CONTROL_URL")) {
            registro.add(variable, () -> url);
        }
    }

    // Puerto en el que arrancó el gateway para esta prueba
    @Value("${local.server.port}")
    int puerto;

    // Cliente HTTP del JDK. HTTP/1.1 para que no intente cambiar a HTTP/2 en cada
    // petición
    private final HttpClient http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();

    @BeforeEach
    void limpiar() {
        rutaRecibida.set(null);
        autorizacionRecibida.set(null);
    }

    @AfterAll
    static void apagarServicioFalso() {
        servicioFalso.stop(0);
    }

    // ---------- Rutas públicas ----------

    @Test
    void loginEsPublicoYLlegaSinElPrefijo() throws Exception {
        HttpResponse<String> respuesta = enviar("POST", "/api/autenticacion/login", null);

        assertEquals(200, respuesta.statusCode());
        // StripPrefix=2: /api/autenticacion/login llega a ms-autenticacion como /login
        assertEquals("POST /login", rutaRecibida.get());
    }

    @Test
    void recuperarContrasenaEsPublico() throws Exception {
        HttpResponse<String> respuesta = enviar("POST", "/api/autenticacion/contrasena/recuperar/solicitar", null);

        assertEquals(200, respuesta.statusCode());
        assertEquals("POST /contrasena/recuperar/solicitar", rutaRecibida.get());
    }

    // ---------- Token ----------

    @Test
    void sinTokenResponde401YNoLlegaAlServicio() throws Exception {
        HttpResponse<String> respuesta = enviar("GET", "/api/clientes/15", null);

        assertEquals(401, respuesta.statusCode());
        assertTrue(respuesta.body().contains("TOKEN_REQUERIDO"));
        assertNull(rutaRecibida.get());
    }

    @Test
    void tokenFirmadoConOtraClaveResponde401() throws Exception {
        String token = crearToken(OTRA_CLAVE, Instant.now().plus(1, ChronoUnit.HOURS));

        HttpResponse<String> respuesta = enviar("GET", "/api/clientes/15", token);

        assertEquals(401, respuesta.statusCode());
        assertTrue(respuesta.body().contains("TOKEN_INVALIDO"));
        assertNull(rutaRecibida.get());
    }

    @Test
    void tokenVencidoResponde401() throws Exception {
        // Vencido hace 2 horas (el validador acepta hasta 60 segundos de diferencia de
        // reloj)
        String token = crearToken(CLAVE, Instant.now().minus(2, ChronoUnit.HOURS));

        HttpResponse<String> respuesta = enviar("GET", "/api/clientes/15", token);

        assertEquals(401, respuesta.statusCode());
        assertTrue(respuesta.body().contains("TOKEN_INVALIDO"));
        assertNull(rutaRecibida.get());
    }

    @Test
    void tokenValidoSeReenviaConElMismoEncabezado() throws Exception {
        String token = crearToken(CLAVE, Instant.now().plus(1, ChronoUnit.HOURS));

        HttpResponse<String> respuesta = enviar("GET", "/api/clientes/15", token);

        assertEquals(200, respuesta.statusCode());
        // /api/clientes/15 llega a ms-clientes como /15, con el token para que revise
        // el permiso
        assertEquals("GET /15", rutaRecibida.get());
        assertEquals("Bearer " + token, autorizacionRecibida.get());
    }

    // ---------- Endpoints internos ----------

    @Test
    void internosBloqueadosAunqueElTokenSeaValido() throws Exception {
        String token = crearToken(CLAVE, Instant.now().plus(1, ChronoUnit.HOURS));

        HttpResponse<String> respuesta = enviar("POST", "/api/autenticacion/internal/usuarios/crear", token);

        assertEquals(403, respuesta.statusCode());
        assertTrue(respuesta.body().contains("ACCESO_DENEGADO"));
        assertNull(rutaRecibida.get());
    }

    // ---------- CORS ----------

    @Test
    void consultaPreviaDelFrontendPermitida() throws Exception {
        HttpResponse<String> respuesta = consultaPrevia("http://localhost:5173");

        assertEquals(200, respuesta.statusCode());
        assertEquals("http://localhost:5173",
                respuesta.headers().firstValue("Access-Control-Allow-Origin").orElse(null));
        // La consulta previa la responde el gateway: no llega al microservicio
        assertNull(rutaRecibida.get());
    }

    @Test
    void consultaPreviaDeOtroOrigenRechazada() throws Exception {
        HttpResponse<String> respuesta = consultaPrevia("http://otro-sitio.test");

        assertEquals(403, respuesta.statusCode());
        assertTrue(respuesta.headers().firstValue("Access-Control-Allow-Origin").isEmpty());
    }

    // ---------- Ayudas ----------

    // Envía una petición al gateway. Si hay token, va en Authorization: Bearer
    private HttpResponse<String> enviar(String metodo, String ruta, String token) throws Exception {
        HttpRequest.Builder peticion = HttpRequest.newBuilder(URI.create("http://localhost:" + puerto + ruta))
                .header("Content-Type", "application/json")
                .method(metodo, metodo.equals("GET")
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString("{}"));
        if (token != null) {
            peticion.header("Authorization", "Bearer " + token);
        }
        return http.send(peticion.build(), HttpResponse.BodyHandlers.ofString());
    }

    // Consulta previa (OPTIONS) que hace el navegador antes de un GET con token
    private HttpResponse<String> consultaPrevia(String origen) throws Exception {
        HttpRequest peticion = HttpRequest.newBuilder(URI.create("http://localhost:" + puerto + "/api/clientes"))
                .method("OPTIONS", HttpRequest.BodyPublishers.noBody())
                .header("Origin", origen)
                .header("Access-Control-Request-Method", "GET")
                .header("Access-Control-Request-Headers", "authorization")
                .build();
        return http.send(peticion, HttpResponse.BodyHandlers.ofString());
    }

    // Crea un token HS256 como lo hace ms-autenticacion, con la clave y el
    // vencimiento indicados
    private static String crearToken(String clave, Instant vence) {
        SecretKeySpec llave = new SecretKeySpec(clave.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        NimbusJwtEncoder firmador = new NimbusJwtEncoder(new ImmutableSecret<>(llave));
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject("1")
                .issuedAt(vence.minus(2, ChronoUnit.HOURS))
                .expiresAt(vence)
                .claim("rol", "Administrador")
                .claim("permisos", List.of("CLIENTE_CONSULTAR"))
                .build();
        JwsHeader encabezado = JwsHeader.with(MacAlgorithm.HS256).build();
        return firmador.encode(JwtEncoderParameters.from(encabezado, claims)).getTokenValue();
    }

    // Servidor HTTP del JDK que hace de microservicio
    private static HttpServer crearServicioFalso() {
        try {
            HttpServer servidor = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            servidor.createContext("/", intercambio -> {
                rutaRecibida.set(intercambio.getRequestMethod() + " " + intercambio.getRequestURI().getPath());
                autorizacionRecibida.set(intercambio.getRequestHeaders().getFirst("Authorization"));
                byte[] cuerpo = "{\"success\":true}".getBytes(StandardCharsets.UTF_8);
                intercambio.getResponseHeaders().add("Content-Type", "application/json");
                intercambio.sendResponseHeaders(200, cuerpo.length);
                try (OutputStream salida = intercambio.getResponseBody()) {
                    salida.write(cuerpo);
                }
            });
            servidor.start();
            return servidor;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo iniciar el servicio falso", e);
        }
    }
}