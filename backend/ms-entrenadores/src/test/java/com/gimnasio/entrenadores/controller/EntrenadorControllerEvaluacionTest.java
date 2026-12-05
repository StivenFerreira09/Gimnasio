package com.gimnasio.entrenadores.controller;

import com.gimnasio.entrenadores.dto.*;
import com.gimnasio.entrenadores.exception.ManejadorErrores;
import com.gimnasio.entrenadores.service.EntrenadorService;
import com.gimnasio.entrenadores.service.Permisos;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// MVC regression tests; no real database, JWT signature validation or gateway.
class EntrenadorControllerEvaluacionTest {
    private EntrenadorService service;
    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        service = mock(EntrenadorService.class);
        Jwt jwt = Jwt.withTokenValue("token-prueba").header("alg", "HS256")
            .subject("1").claim("rol", "Administrador")
            .claim("permisos", List.of("ENTRENADOR_REGISTRAR", "ENTRENADOR_CONSULTAR")).build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));
        mvc = MockMvcBuilders.standaloneSetup(new EntrenadorController(service, new Permisos("rol", "permisos", "sub")))
            .setControllerAdvice(new ManejadorErrores())
            .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver()).build();
    }

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void rutasRaizAdmitenAmbasVariantes() throws Exception {
        assertEquals(List.of("", "/"), List.of(EntrenadorController.class
            .getMethod("listar", Jwt.class).getAnnotation(GetMapping.class).value()));
        assertEquals(List.of("", "/"), List.of(EntrenadorController.class
            .getMethod("registrar", DatosUsuario.class, Jwt.class).getAnnotation(PostMapping.class).value()));
        when(service.listar()).thenReturn(new ResultadoConsulta<>(List.of(), "Consulta exitosa"));
        mvc.perform(get("/"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void registrarEnRaizConserva201() throws Exception {
        when(service.registrar(any(DatosUsuario.class), eq("token-prueba")))
            .thenReturn(new FichaUsuario(15L, "Prueba", "123", "prueba@example.test", null, "Activo"));
        mvc.perform(post("/").contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"nombre":"Prueba","documento":"123","correo":"prueba@example.test"}
                """))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.idUsuario").value(15));
    }

    @Test
    void accesoDenegadoConApiResponse() throws Exception {
        when(service.listar()).thenThrow(new AccessDeniedException("detalle privado"));
        mvc.perform(get("/"))
            .andExpect(status().isForbidden()).andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.error.code").value("HTTP_403"))
            .andExpect(jsonPath("$.error.message").value("No tiene permiso para esta operacion"));
    }

    @Test
    void errorInesperadoConApiResponseSinDetallesInternos() throws Exception {
        when(service.listar()).thenThrow(new IllegalStateException("detalle privado"));
        mvc.perform(get("/"))
            .andExpect(status().isInternalServerError()).andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.error.code").value("HTTP_500"))
            .andExpect(jsonPath("$.error.message").value("Ocurrio un error interno en el servidor"))
            .andExpect(jsonPath("$.trace").doesNotExist());
    }

    @Test
    void conservaErroresDeNegocioYDeValidacion() throws Exception {
        when(service.consultar(15L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "No encontrado"));
        mvc.perform(get("/15"))
            .andExpect(status().isNotFound()).andExpect(jsonPath("$.error.code").value("HTTP_404"));
        mvc.perform(get("/no-es-id"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error.code").value("HTTP_400"));
        mvc.perform(post("/").contentType(MediaType.APPLICATION_JSON).content("{"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error.code").value("JSON_INVALIDO"));
    }
}
