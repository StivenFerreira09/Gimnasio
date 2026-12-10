package com.gimnasio.ms_notificaciones.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import com.gimnasio.ms_notificaciones.entity.Configuracion;
import com.gimnasio.ms_notificaciones.repository.AvisoVencimientoRepository;
import com.gimnasio.ms_notificaciones.repository.ConfiguracionRepository;
import com.gimnasio.ms_notificaciones.repository.MembresiaReadRepository;
import com.gimnasio.ms_notificaciones.repository.MembresiaReadRepository.VencimientoProximo;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class NotificacionServiceTest {

    @Mock JavaMailSender mailSender;
    @Mock AvisoVencimientoRepository avisoRepo;
    @Mock MembresiaReadRepository membresiaReadRepo;
    @Mock ConfiguracionRepository configRepo;
    @InjectMocks NotificacionService service;

    private Configuracion config7() {
        Configuracion c = mock(Configuracion.class);
        when(c.getDiasAvisoVencimiento()).thenReturn(7);
        return c;
    }

    private VencimientoProximo vencimiento() {
        VencimientoProximo v = mock(VencimientoProximo.class);
        when(v.getIdMembresia()).thenReturn(5L);
        when(v.getCorreo()).thenReturn("c@x.com");
        when(v.getNombre()).thenReturn("Cliente");
        when(v.getFechaVencimiento()).thenReturn(LocalDate.now().plusDays(3));
        return v;
    }

    @Test
    void noDuplicaAvisoYaEnviadoRN58() {
        Configuracion c = config7();
        VencimientoProximo v = vencimiento();
        when(configRepo.findById(1L)).thenReturn(Optional.of(c));
        when(membresiaReadRepo.proximosAVencer(any(), any())).thenReturn(List.of(v));
        when(avisoRepo.existsByIdMembresia(5L)).thenReturn(true);
        service.avisarVencimientos();
        verify(mailSender, never()).send(any(SimpleMailMessage.class));
        verify(avisoRepo, never()).save(any());
    }

    @Test
    void enviaYGuardaAviso() {
        Configuracion c = config7();
        VencimientoProximo v = vencimiento();
        when(configRepo.findById(1L)).thenReturn(Optional.of(c));
        when(membresiaReadRepo.proximosAVencer(any(), any())).thenReturn(List.of(v));
        when(avisoRepo.existsByIdMembresia(5L)).thenReturn(false);
        service.avisarVencimientos();
        verify(mailSender).send(any(SimpleMailMessage.class));
        verify(avisoRepo).save(argThat(a -> a.getIdMembresia().equals(5L)));
    }

    @Test
    void siCorreoFallaNoGuardaYReintentara() {
        Configuracion c = config7();
        VencimientoProximo v = vencimiento();
        when(configRepo.findById(1L)).thenReturn(Optional.of(c));
        when(membresiaReadRepo.proximosAVencer(any(), any())).thenReturn(List.of(v));
        when(avisoRepo.existsByIdMembresia(5L)).thenReturn(false);
        doThrow(new RuntimeException("smtp caido")).when(mailSender).send(any(SimpleMailMessage.class));
        service.avisarVencimientos();
        verify(avisoRepo, never()).save(any());
    }

    @Test
    void enviarEnlaceUsaCorreoDestino() {
        service.enviarEnlaceContrasena("c@x.com", "http://link");
        ArgumentCaptor<SimpleMailMessage> cap = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(cap.capture());
        assertEquals("c@x.com", cap.getValue().getTo()[0]);
        assertTrue(cap.getValue().getSubject().toLowerCase().contains("contrasena"));
    }
}
