package com.gimnasio.panelcontrol;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class MsPanelControlApplication {
    public static void main(String[] args) { SpringApplication.run(MsPanelControlApplication.class, args); }

    // Reloj del gimnasio: "hoy" para vencidas y proximas a vencer se calcula en America/Bogota.
    @Bean Clock reloj(@Value("${gimnasio.zona-horaria}") String zona) { return Clock.system(ZoneId.of(zona)); }
}
