package com.gimnasio.panelcontrol.service;

import com.gimnasio.panelcontrol.dto.*;
import com.gimnasio.panelcontrol.entity.Configuracion;
import com.gimnasio.panelcontrol.repository.*;
import java.time.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PanelService {
    private final IndicadoresRepository indicadores;
    private final ConfiguracionRepository configuracion;
    private final Clock reloj;

    public PanelService(IndicadoresRepository indicadores,ConfiguracionRepository configuracion,Clock reloj) {
        this.indicadores=indicadores; this.configuracion=configuracion; this.reloj=reloj;
    }

    /** RF-24 / CA-24: metricas actuales, calculadas en cada consulta (RN-27). */
    @Transactional(readOnly=true)
    public Indicadores indicadores() {
        LocalDate hoy=LocalDate.now(reloj);
        int dias=leer().getDiasAvisoVencimiento();
        return new Indicadores(hoy,dias,
            indicadores.clientesActivos(),
            indicadores.membresiasActivas(hoy),
            indicadores.membresiasVencidas(hoy),
            indicadores.membresiasProximasAVencer(hoy,hoy.plusDays(dias)),
            indicadores.actividadesProgramadas());
    }

    @Transactional(readOnly=true)
    public ConfiguracionAviso consultarConfiguracion() { return new ConfiguracionAviso(leer().getDiasAvisoVencimiento()); }

    /** RF-36 / CA-36: aplica a todas las membresias del gimnasio (RN-49). */
    @Transactional
    public ConfiguracionAviso configurar(ConfiguracionAviso datos) {
        Integer dias=datos.diasAvisoVencimiento();
        if(dias==null || dias<1) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Los dias de aviso deben ser 1 o mas");
        Configuracion c=configuracion.findById(Configuracion.ID_UNICO).orElseGet(()->new Configuracion(dias));
        c.setDiasAvisoVencimiento(dias);
        return new ConfiguracionAviso(configuracion.save(c).getDiasAvisoVencimiento());
    }

    // schema.sql siembra la fila con 7 dias; si falta, la base no se inicializo con el script.
    private Configuracion leer() {
        return configuracion.findById(Configuracion.ID_UNICO).orElseThrow(()->new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
            "Falta la configuracion inicial: ejecute database/schema.sql"));
    }
}
