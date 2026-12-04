package com.gimnasio.entrenadores.service;

import com.gimnasio.entrenadores.client.AutenticacionClient;
import com.gimnasio.entrenadores.dto.*;
import com.gimnasio.entrenadores.repository.EntrenadorRepository;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EntrenadorServiceTest {
    private final EntrenadorRepository repo=mock(EntrenadorRepository.class);
    private final AutenticacionClient auth=mock(AutenticacionClient.class);
    private final EntrenadorService servicio=new EntrenadorService(repo,auth);
    @Test void listaVacia() {
        when(repo.listar()).thenReturn(List.of());
        assertTrue(servicio.listar().resultados().isEmpty());
    }
    @Test void documentoOCorreoDuplicado() {
        var d=new DatosUsuario("Prueba","1001","prueba@example.test",null);
        when(repo.duplicados(d.correo(),d.documento(),null)).thenReturn(1L);
        assertEquals(409,assertThrows(ResponseStatusException.class,()->servicio.registrar(d,"test")).getStatusCode().value());
        verifyNoInteractions(auth);
    }
    @Test void consultaInexistente() {
        when(repo.ficha(999L)).thenReturn(Optional.empty());
        assertEquals(404,assertThrows(ResponseStatusException.class,()->servicio.consultar(999L)).getStatusCode().value());
    }
    @Test void registroDelegaEnAutenticacion() {
        var d=new DatosUsuario("Prueba","1001","prueba@example.test",null);
        var ficha=mock(EntrenadorRepository.Ficha.class);
        when(ficha.getIdUsuario()).thenReturn(10L);
        when(auth.crear(d,"Entrenador","test")).thenReturn(10L);
        when(repo.ficha(10L)).thenReturn(Optional.of(ficha));
        assertEquals(10L,servicio.registrar(d,"test").idUsuario());
        verify(auth).crear(d,"Entrenador","test");
    }
    @Test void cambioSinConfirmacion() {
        when(repo.ficha(1L)).thenReturn(Optional.of(mock(EntrenadorRepository.Ficha.class)));
        assertEquals(400,assertThrows(ResponseStatusException.class,()->servicio.estado(1L,new CambioEstado(CambioEstado.Estado.Inactivo,false),"test")).getStatusCode().value());
        verifyNoInteractions(auth);
    }
    @Test void desactivarConProgramaciones() {
        when(repo.ficha(1L)).thenReturn(Optional.of(mock(EntrenadorRepository.Ficha.class)));
        when(repo.programadas(1L)).thenReturn(1L);
        assertEquals(409,assertThrows(ResponseStatusException.class,()->servicio.estado(1L,new CambioEstado(CambioEstado.Estado.Inactivo,true),"test")).getStatusCode().value());
        verifyNoInteractions(auth);
    }
    @Test void edicionDelegaEnAutenticacion() {
        var d=new DatosUsuario("Prueba","1001","prueba@example.test",null);
        var ficha=mock(EntrenadorRepository.Ficha.class);
        when(ficha.getIdUsuario()).thenReturn(10L);
        when(repo.ficha(10L)).thenReturn(Optional.of(ficha));
        assertEquals(10L,servicio.editar(10L,d,"test").idUsuario());
        verify(auth).editar(10L,d,"test");
    }
    @Test void cambioConfirmadoDelegaEnAutenticacion() {
        var ficha=mock(EntrenadorRepository.Ficha.class);
        when(ficha.getIdUsuario()).thenReturn(10L);
        when(repo.ficha(10L)).thenReturn(Optional.of(ficha));
        var cambio=new CambioEstado(CambioEstado.Estado.Inactivo,true);
        assertEquals(10L,servicio.estado(10L,cambio,"test").idUsuario());
        verify(auth).estado(10L,cambio,"test");
    }
}
