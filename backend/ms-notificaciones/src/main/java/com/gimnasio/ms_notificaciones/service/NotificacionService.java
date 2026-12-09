package com.gimnasio.ms_notificaciones.service;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gimnasio.ms_notificaciones.entity.AvisoVencimiento;
import com.gimnasio.ms_notificaciones.entity.Configuracion;
import com.gimnasio.ms_notificaciones.repository.AvisoVencimientoRepository;
import com.gimnasio.ms_notificaciones.repository.ConfiguracionRepository;
import com.gimnasio.ms_notificaciones.repository.MembresiaReadRepository;
import com.gimnasio.ms_notificaciones.repository.MembresiaReadRepository.VencimientoProximo;

@Service
public class NotificacionService {

    private static final Logger log = LoggerFactory.getLogger(NotificacionService.class);

    private final JavaMailSender mailSender;
    private final AvisoVencimientoRepository avisoRepo;
    private final MembresiaReadRepository membresiaReadRepo;
    private final ConfiguracionRepository configRepo;
    private final String remitente;

    public NotificacionService(JavaMailSender mailSender,
                               AvisoVencimientoRepository avisoRepo,
                               MembresiaReadRepository membresiaReadRepo,
                               ConfiguracionRepository configRepo,
                               @Value("${notificaciones.remitente}") String remitente) {
        this.mailSender = mailSender;
        this.avisoRepo = avisoRepo;
        this.membresiaReadRepo = membresiaReadRepo;
        this.configRepo = configRepo;
        this.remitente = remitente;
    }

    /** RF-40: lo llama ms-autenticacion por /internal. */
    public void enviarEnlaceContrasena(String correo, String enlace) {
        enviar(correo, "Crea tu contrasena - Gimnasio",
                "Hola:\n\nPara crear tu contrasena entra a este enlace:\n" + enlace
                + "\n\nSi no solicitaste esto, ignora este mensaje.");
    }

    /** RN-53: codigo de recuperacion. */
    public void enviarCodigoRecuperacion(String correo, String codigo) {
        enviar(correo, "Codigo de recuperacion - Gimnasio",
                "Tu codigo de recuperacion es: " + codigo
                + "\n\nExpira en pocos minutos. Si no lo solicitaste, ignora este mensaje.");
    }

    /** RF-41: revisa membresias por vencer y avisa. Los dias salen de configuracion (RF-36). */
    @Scheduled(cron = "${notificaciones.cron:0 0 8 * * *}")
    @Transactional
    public void avisarVencimientos() {
        int dias = configRepo.findById(1L)
                .map(Configuracion::getDiasAvisoVencimiento).orElse(7);
        LocalDate hoy = LocalDate.now();
        for (VencimientoProximo v : membresiaReadRepo.proximosAVencer(hoy, hoy.plusDays(dias))) {
            if (avisoRepo.existsByIdMembresia(v.getIdMembresia())) {
                continue; // RN-58: ya se aviso esta membresia
            }
            try {
                enviar(v.getCorreo(), "Tu membresia esta por vencer",
                        "Hola " + v.getNombre() + ":\n\nTu membresia vence el "
                        + v.getFechaVencimiento() + ". Renuevala para no perder el acceso.\n\n- Gimnasio");
                AvisoVencimiento aviso = new AvisoVencimiento();
                aviso.setIdMembresia(v.getIdMembresia());
                aviso.setFechaEnvio(LocalDateTime.now());
                avisoRepo.save(aviso);
                log.info("Aviso de vencimiento enviado para la membresia {}", v.getIdMembresia());
            } catch (Exception e) {
                log.error("Fallo el aviso de la membresia {}; se reintentara en la siguiente ejecucion",
                        v.getIdMembresia(), e);
            }
        }
    }

    private void enviar(String para, String asunto, String texto) {
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(remitente);
        msg.setTo(para);
        msg.setSubject(asunto);
        msg.setText(texto);
        mailSender.send(msg);
    }
}
