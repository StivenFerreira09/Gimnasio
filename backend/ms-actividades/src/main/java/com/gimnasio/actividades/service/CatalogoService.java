package com.gimnasio.actividades.service;

import com.gimnasio.actividades.dto.*;
import com.gimnasio.actividades.entity.*;
import com.gimnasio.actividades.repository.*;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

// RF-31 (actividades) y RF-32 (espacios).
@Service
public class CatalogoService {
    private final ActividadRepository actividades;
    private final EspacioRepository espacios;

    public CatalogoService(ActividadRepository actividades,EspacioRepository espacios) {
        this.actividades=actividades; this.espacios=espacios;
    }

    // ---------- Actividades ----------

    @Transactional(readOnly=true)
    public ResultadoConsulta<ActividadRespuesta> listarActividades() {
        List<ActividadRespuesta> lista=actividades.findAllByOrderByNombreAscIdAsc().stream().map(CatalogoService::map).toList();
        return new ResultadoConsulta<>(lista,lista.isEmpty()?"No hay actividades registradas":"Consulta exitosa");
    }

    @Transactional(readOnly=true)
    public ActividadRespuesta consultarActividad(Long id) { return map(buscarActividad(id)); }

    @Transactional
    public ActividadRespuesta registrarActividad(ActividadSolicitud s) {
        return map(actividades.save(new Actividad(s.nombre().trim(),s.descripcion().trim(),s.capacidadMaxima())));
    }

    @Transactional
    public ActividadRespuesta editarActividad(Long id,ActividadSolicitud s) {
        Actividad a=buscarActividad(id);
        a.actualizar(s.nombre().trim(),s.descripcion().trim(),s.capacidadMaxima());
        return map(a);
    }

    // CA-31: desactivar no borra asociaciones ni programaciones; solo impide programarla de nuevo (RN-55).
    @Transactional
    public ActividadRespuesta cambiarEstadoActividad(Long id,CambioEstadoActividad c) {
        if(!Boolean.TRUE.equals(c.confirmado())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Debe confirmar el cambio de estado");
        Actividad a=buscarActividad(id);
        a.setEstado(c.estado());
        return map(a);
    }

    private Actividad buscarActividad(Long id) {
        return actividades.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Actividad no encontrada"));
    }

    static ActividadRespuesta map(Actividad a) {
        return new ActividadRespuesta(a.getId(),a.getNombre(),a.getDescripcion(),a.getCapacidadMaxima(),a.getEstado().name());
    }

    // ---------- Espacios ----------

    @Transactional(readOnly=true)
    public ResultadoConsulta<EspacioRespuesta> listarEspacios() {
        List<EspacioRespuesta> lista=espacios.findAllByOrderByNombreAscIdAsc().stream().map(CatalogoService::map).toList();
        return new ResultadoConsulta<>(lista,lista.isEmpty()?"No hay espacios registrados":"Consulta exitosa");
    }

    @Transactional(readOnly=true)
    public EspacioRespuesta consultarEspacio(Long id) { return map(buscarEspacio(id)); }

    @Transactional
    public EspacioRespuesta registrarEspacio(EspacioSolicitud s) {
        return map(espacios.save(new Espacio(s.nombre().trim(),s.capacidad())));
    }

    @Transactional
    public EspacioRespuesta editarEspacio(Long id,EspacioSolicitud s) {
        Espacio e=buscarEspacio(id);
        e.actualizar(s.nombre().trim(),s.capacidad());
        return map(e);
    }

    private Espacio buscarEspacio(Long id) {
        return espacios.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Espacio no encontrado"));
    }

    static EspacioRespuesta map(Espacio e) { return new EspacioRespuesta(e.getId(),e.getNombre(),e.getCapacidad()); }
}
