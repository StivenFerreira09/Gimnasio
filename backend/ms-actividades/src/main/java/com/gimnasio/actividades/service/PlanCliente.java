package com.gimnasio.actividades.service;

import com.gimnasio.actividades.dto.InfoMembresia;
import com.gimnasio.actividades.repository.*;
import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

// Lee la membresia vigente del cliente y calcula lo que su plan le permite (RN-21, RN-39, RN-40, RN-41).
@Component
public class PlanCliente {
    private final MembresiaRepository membresias;
    private final InscripcionRepository inscripciones;
    private final Clock reloj;

    public PlanCliente(MembresiaRepository membresias,InscripcionRepository inscripciones,Clock reloj) {
        this.membresias=membresias; this.inscripciones=inscripciones; this.reloj=reloj;
    }

    /** Plan vigente del cliente. reglas: actividad incluida -> su limite (o sin limite). */
    public record Plan(Long idCliente,LocalDate inicio,LocalDate vencimiento,Map<Long,MembresiaRepository.Regla> reglas) {
        public Optional<MembresiaRepository.Regla> regla(Long actividad) { return Optional.ofNullable(reglas.get(actividad)); }
    }

    public LocalDate hoy() { return LocalDate.now(reloj); }

    /** Vacio si el cliente no tiene una membresia activa hoy. */
    public Optional<Plan> cargar(Long cliente) {
        return membresias.vigente(cliente,hoy()).map(m->new Plan(cliente,LocalDate.parse(m.getFechaInicio()),
            LocalDate.parse(m.getFechaVencimiento()),
            membresias.reglas(m.getIdTipoMembresia()).stream()
                .collect(Collectors.toMap(MembresiaRepository.Regla::getIdActividad,Function.identity()))));
    }

    /** Inscripciones que le quedan en el periodo del limite; null si la actividad no tiene limite. */
    public Integer restantes(Plan plan,MembresiaRepository.Regla regla) {
        if(regla.getLimite()==null) return null;
        LocalDate[] v=ventana(regla.getPeriodoLimite(),hoy(),plan.inicio(),plan.vencimiento());
        long usadas=inscripciones.usadasEnPeriodo(plan.idCliente(),regla.getIdActividad(),v[0],v[1]);
        return (int)Math.max(0,regla.getLimite()-usadas);
    }

    /** RF-14 para el Cliente: si la actividad esta en su plan y cuantas inscripciones le quedan. */
    public InfoMembresia info(Optional<Plan> plan,Long actividad) {
        if(plan.isEmpty()) return new InfoMembresia(false,null,null,null,"No tiene una membresia activa");
        Optional<MembresiaRepository.Regla> regla=plan.get().regla(actividad);
        if(regla.isEmpty()) return new InfoMembresia(false,null,null,null,"No puede inscribirse con su plan actual");
        MembresiaRepository.Regla r=regla.get();
        Integer restantes=restantes(plan.get(),r);
        if(restantes==null) return new InfoMembresia(true,null,null,null,"Incluida en su membresia, sin limite");
        return new InfoMembresia(true,r.getLimite(),r.getPeriodoLimite(),restantes,
            "Le quedan "+restantes+" de "+r.getLimite()+" inscripciones "+describir(r.getPeriodoLimite()));
    }

    /**
     * Ventana del limite, con las mismas reglas que las consultas 4a, 4b y 4c del documento de base de datos:
     * Semana = lunes a domingo, Mes = mes calendario, Vigencia = inicio a vencimiento de la membresia.
     */
    static LocalDate[] ventana(String periodo,LocalDate hoy,LocalDate inicio,LocalDate vencimiento) {
        return switch(periodo) {
            case "Semana" -> new LocalDate[]{hoy.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)),hoy.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))};
            case "Mes" -> new LocalDate[]{hoy.withDayOfMonth(1),hoy.with(TemporalAdjusters.lastDayOfMonth())};
            case "Vigencia" -> new LocalDate[]{inicio,vencimiento};
            default -> throw new IllegalStateException("Periodo de limite desconocido: "+periodo);
        };
    }

    static String describir(String periodo) {
        return switch(periodo) {
            case "Semana" -> "esta semana";
            case "Mes" -> "este mes";
            default -> "durante la vigencia de su membresia";
        };
    }
}
