package com.gimnasio.ms_membresias.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;

import com.gimnasio.ms_membresias.dto.MembresiaRequest;
import com.gimnasio.ms_membresias.dto.MembresiaResponse;
import com.gimnasio.ms_membresias.entity.Membresia;
import com.gimnasio.ms_membresias.entity.TipoMembresia;
import com.gimnasio.ms_membresias.entity.Usuario;
import com.gimnasio.ms_membresias.exception.ReglaNegocioException;
import com.gimnasio.ms_membresias.repository.ClienteRepository;
import com.gimnasio.ms_membresias.repository.MembresiaRepository;
import com.gimnasio.ms_membresias.repository.TipoMembresiaRepository;
import com.gimnasio.ms_membresias.repository.UsuarioRepository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MembresiaServiceTest {

    @Mock MembresiaRepository membresiaRepo;
    @Mock TipoMembresiaRepository tipoRepo;
    @Mock ClienteRepository clienteRepo;
    @Mock UsuarioRepository usuarioRepo;
    @InjectMocks MembresiaService service;

    private TipoMembresia tipo() {
        TipoMembresia t = new TipoMembresia();
        t.setNombre("Mensual");
        t.setDuracion(30);
        t.setUnidadDuracion(TipoMembresia.UnidadDuracion.Dias);
        return t;
    }

    private Usuario usuarioActivo() {
        Usuario u = new Usuario();
        u.setEstado(Usuario.Estado.Activo);
        return u;
    }

    private Jwt jwtCliente(String sub) {
        return Jwt.withTokenValue("t").header("alg", "HS256").claim("rol", "Cliente").subject(sub).build();
    }

    @Test
    void asignarCalculaVencimientoYEstadoActiva() {
        when(clienteRepo.existsById(1L)).thenReturn(true);
        when(usuarioRepo.findById(1L)).thenReturn(Optional.of(usuarioActivo()));
        when(membresiaRepo.existsByClienteIdAndEstadoNot(1L, Membresia.Estado.Reemplazada)).thenReturn(false);
        when(tipoRepo.findById(1L)).thenReturn(Optional.of(tipo()));
        when(membresiaRepo.save(any(Membresia.class))).thenAnswer(i -> i.getArgument(0));
        MembresiaResponse r = service.asignar(new MembresiaRequest(1L, 1L, LocalDate.of(2026, 12, 10)));
        assertEquals(LocalDate.of(2027, 1, 9), r.fechaVencimiento());
        assertEquals("Activa", r.estado());
    }

    @Test
    void asignarConMembresiaVigenteFallaRN38() {
        when(clienteRepo.existsById(1L)).thenReturn(true);
        when(usuarioRepo.findById(1L)).thenReturn(Optional.of(usuarioActivo()));
        when(membresiaRepo.existsByClienteIdAndEstadoNot(1L, Membresia.Estado.Reemplazada)).thenReturn(true);
        assertThrows(ReglaNegocioException.class, () -> service.asignar(new MembresiaRequest(1L, 1L, null)));
    }

    @Test
    void renovarSinMembresiaActivaFalla() {
        when(clienteRepo.existsById(1L)).thenReturn(true);
        when(usuarioRepo.findById(1L)).thenReturn(Optional.of(usuarioActivo()));
        when(membresiaRepo.findByClienteIdAndEstado(1L, Membresia.Estado.Activa)).thenReturn(List.of());
        assertThrows(ReglaNegocioException.class, () -> service.renovar(new MembresiaRequest(1L, 1L, null)));
    }

    @Test
    void renovarMarcaReemplazadaYCreaNueva() {
        Membresia vieja = new Membresia();
        when(clienteRepo.existsById(1L)).thenReturn(true);
        when(usuarioRepo.findById(1L)).thenReturn(Optional.of(usuarioActivo()));
        when(membresiaRepo.findByClienteIdAndEstado(1L, Membresia.Estado.Activa)).thenReturn(List.of(vieja));
        when(tipoRepo.findById(1L)).thenReturn(Optional.of(tipo()));
        when(membresiaRepo.save(any(Membresia.class))).thenAnswer(i -> i.getArgument(0));
        service.renovar(new MembresiaRequest(1L, 1L, null));
        assertEquals(Membresia.Estado.Reemplazada, vieja.getEstado());
        verify(membresiaRepo).save(any(Membresia.class));
    }

    @Test
    void clienteNoPuedeVerMembresiasDeOtroRN36() {
        when(clienteRepo.existsById(1L)).thenReturn(true);
        assertThrows(AccessDeniedException.class, () -> service.listarPorCliente(1L, jwtCliente("2")));
    }
}
