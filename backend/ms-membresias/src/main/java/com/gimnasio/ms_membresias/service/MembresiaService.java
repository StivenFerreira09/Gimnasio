package com.gimnasio.ms_membresias.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gimnasio.ms_membresias.dto.MembresiaRequest;
import com.gimnasio.ms_membresias.dto.MembresiaResponse;
import com.gimnasio.ms_membresias.entity.Membresia;
import com.gimnasio.ms_membresias.entity.TipoMembresia;
import com.gimnasio.ms_membresias.entity.Usuario;
import com.gimnasio.ms_membresias.exception.ReglaNegocioException;
import com.gimnasio.ms_membresias.exception.ResourceNotFoundException;
import com.gimnasio.ms_membresias.repository.ClienteRepository;
import com.gimnasio.ms_membresias.repository.MembresiaRepository;
import com.gimnasio.ms_membresias.repository.TipoMembresiaRepository;
import com.gimnasio.ms_membresias.repository.UsuarioRepository;

@Service
public class MembresiaService {

    public enum FiltroConsulta { Activas, Vencidas, ProximasVencer }

    private final MembresiaRepository membresiaRepo;
    private final TipoMembresiaRepository tipoRepo;
    private final ClienteRepository clienteRepo;
    private final UsuarioRepository usuarioRepo;

    public MembresiaService(MembresiaRepository membresiaRepo, TipoMembresiaRepository tipoRepo,
                            ClienteRepository clienteRepo, UsuarioRepository usuarioRepo) {
        this.membresiaRepo = membresiaRepo;
        this.tipoRepo = tipoRepo;
        this.clienteRepo = clienteRepo;
        this.usuarioRepo = usuarioRepo;
    }

    @Transactional
    public MembresiaResponse asignar(MembresiaRequest req) {
        validarCliente(req.clienteId());
        if (membresiaRepo.existsByClienteIdAndEstadoNot(req.clienteId(), Membresia.Estado.Reemplazada)) {
            throw new ReglaNegocioException("El cliente ya tiene una membresía vigente: use /renovar (RN-38)");
        }
        return guardar(req, tipo(req.tipoMembresiaId()));
    }

    @Transactional
    public MembresiaResponse renovar(MembresiaRequest req) {
        validarCliente(req.clienteId());
        List<Membresia> activas = membresiaRepo.findByClienteIdAndEstado(req.clienteId(), Membresia.Estado.Activa);
        if (activas.isEmpty()) {
            throw new ReglaNegocioException("El cliente no tiene membresía activa para renovar");
        }
        // Primero Reemplazada y luego la nueva: el trigger RN-38 exige este orden
        activas.forEach(m -> m.setEstado(Membresia.Estado.Reemplazada));
        return guardar(req, tipo(req.tipoMembresiaId()));
    }

    @Transactional(readOnly = true)
    public List<MembresiaResponse> listarPorCliente(Long clienteId, Jwt jwt) {
        if (!clienteRepo.existsById(clienteId)) {
            throw new ResourceNotFoundException("Cliente no existe");
        }
        // RN-36: la PK de cliente ES el id_usuario, así que se compara directo con el sub
        if ("Cliente".equals(jwt.getClaimAsString("rol"))
                && !clienteId.equals(Long.valueOf(jwt.getSubject()))) {
            throw new AccessDeniedException("Solo puedes consultar tu propia membresía");
        }
        return membresiaRepo.findByClienteId(clienteId).stream().map(MembresiaResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<MembresiaResponse> consultarEstado(FiltroConsulta filtro) {
        LocalDate hoy = LocalDate.now();
        List<Membresia> resultado = switch (filtro) {
            case Activas -> membresiaRepo.findByEstado(Membresia.Estado.Activa);
            case Vencidas -> membresiaRepo.findByEstado(Membresia.Estado.Vencida);
            case ProximasVencer -> membresiaRepo.findByEstadoAndFechaVencimientoBetween(
                    Membresia.Estado.Activa, hoy, hoy.plusDays(membresiaRepo.diasAvisoVencimiento()));
        };
        return resultado.stream().map(MembresiaResponse::from).toList();
    }

    private void validarCliente(Long clienteId) {
        if (!clienteRepo.existsById(clienteId)) {
            throw new ResourceNotFoundException("Cliente no existe");
        }
        Usuario u = usuarioRepo.findById(clienteId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario del cliente no existe"));
        if (u.getEstado() != Usuario.Estado.Activo) {
            throw new ReglaNegocioException("El cliente está inactivo");
        }
    }

    private TipoMembresia tipo(Long id) {
        return tipoRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tipo de membresía no existe"));
    }

    private MembresiaResponse guardar(MembresiaRequest req, TipoMembresia tipo) {
        LocalDate inicio = req.fechaInicio() != null ? req.fechaInicio() : LocalDate.now();
        Membresia m = new Membresia();
        m.setClienteId(req.clienteId());
        m.setTipoMembresia(tipo);
        m.setFechaInicio(inicio);
        m.setFechaVencimiento(type(tipo, inicio));
        m.setEstado(Membresia.Estado.Activa);
        return MembresiaResponse.from(membresiaRepo.save(m));
    }

    private LocalDate type(TipoMembresia t, LocalDate inicio) {
        return t.getUnidadDuracion() == TipoMembresia.UnidadDuracion.Meses
                ? inicio.plusMonths(t.getDuracion())
                : inicio.plusDays(t.getDuracion());
    }
}