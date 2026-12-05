package com.gimnasio.autenticacion.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gimnasio.autenticacion.dto.ActualizarPermisosRequest;
import com.gimnasio.autenticacion.dto.CambiarRolRequest;
import com.gimnasio.autenticacion.dto.PermisoResponse;
import com.gimnasio.autenticacion.dto.RolResponse;
import com.gimnasio.autenticacion.dto.UsuarioResponse;
import com.gimnasio.autenticacion.entity.NombreRol;
import com.gimnasio.autenticacion.entity.Permiso;
import com.gimnasio.autenticacion.entity.Rol;
import com.gimnasio.autenticacion.entity.Usuario;
import com.gimnasio.autenticacion.exception.CambioRolPropioException;
import com.gimnasio.autenticacion.exception.PermisoExclusivoException;
import com.gimnasio.autenticacion.exception.RecursoNoEncontradoException;
import com.gimnasio.autenticacion.exception.UsuarioNoEncontradoException;
import com.gimnasio.autenticacion.repository.PermisoRepository;
import com.gimnasio.autenticacion.repository.RolRepository;
import com.gimnasio.autenticacion.repository.UsuarioRepository;

// Servicio de roles y permisos. Solo lo usa el Administrador
@Service
public class RolService {

    // Permisos exclusivos del Administrador: no se le quitan ni se asignan a otro
    // rol
    private static final List<String> PERMISOS_EXCLUSIVOS = List.of(
            "ROL_PERMISO_ADMINISTRAR", "USUARIO_ADMINISTRATIVO_REGISTRAR");

    // inyecto las dependencias que necesita el servicio
    private RolRepository rolRepository;
    private PermisoRepository permisoRepository;
    private UsuarioRepository usuarioRepository;

    public RolService(RolRepository rolRepository, PermisoRepository permisoRepository,
            UsuarioRepository usuarioRepository) {
        this.rolRepository = rolRepository;
        this.permisoRepository = permisoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // Lista los roles con sus permisos
    // readOnly: solo consulta; la transacción se necesita para cargar los permisos
    // de cada rol
    @Transactional(readOnly = true)
    public List<RolResponse> listarRoles() {
        List<RolResponse> roles = new ArrayList<>();
        for (Rol rol : rolRepository.findAll()) {
            roles.add(convertirRol(rol));
        }
        return roles;
    }

    // Lista todos los permisos del sistema
    public List<PermisoResponse> listarPermisos() {
        List<PermisoResponse> permisos = new ArrayList<>();
        for (Permiso permiso : permisoRepository.findAll()) {
            permisos.add(convertirPermiso(permiso));
        }
        return permisos;
    }

    // Reemplaza los permisos de un rol
    @Transactional
    public RolResponse actualizarPermisos(Long idRol, ActualizarPermisosRequest datos) {
        // 1. El rol debe existir
        Rol rol = rolRepository.findById(idRol)
                .orElseThrow(() -> new RecursoNoEncontradoException("rol", idRol));

        // 2. Se buscan los permisos pedidos: todos deben existir. Los repetidos se
        // ignoran
        List<Permiso> permisos = new ArrayList<>();
        List<String> nombres = new ArrayList<>();
        for (Long idPermiso : datos.getIdsPermisos()) {
            Permiso permiso = permisoRepository.findById(idPermiso)
                    .orElseThrow(() -> new RecursoNoEncontradoException("permiso", idPermiso));
            if (!nombres.contains(permiso.getNombre())) {
                permisos.add(permiso);
                nombres.add(permiso.getNombre());
            }
        }

        // 3. Los permisos exclusivos: el Administrador debe conservarlos y ningún otro
        // rol puede tenerlos
        for (String exclusivo : PERMISOS_EXCLUSIVOS) {
            boolean loTiene = nombres.contains(exclusivo);
            if (rol.getNombre() == NombreRol.Administrador && !loTiene) {
                throw new PermisoExclusivoException(exclusivo);
            }
            if (rol.getNombre() != NombreRol.Administrador && loTiene) {
                throw new PermisoExclusivoException(exclusivo);
            }
        }

        // 4. Se reemplazan los permisos y se guarda
        rol.setPermisos(permisos);
        Rol rolGuardado = rolRepository.save(rol);

        return convertirRol(rolGuardado);
    }

    // Cambia el rol de un usuario
    // jwt: token del administrador que hace el cambio
    @Transactional
    public UsuarioResponse cambiarRolUsuario(Long idUsuario, CambiarRolRequest datos, Jwt jwt) {
        // 1. Nadie puede cambiar su propio rol
        if (idUsuario.toString().equals(jwt.getSubject())) {
            throw new CambioRolPropioException();
        }

        // 2. El usuario debe existir
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new UsuarioNoEncontradoException(idUsuario));

        // 3. Se busca el nuevo rol
        Rol rol = rolRepository.findByNombre(datos.getRol())
                .orElseThrow(() -> new RuntimeException("El rol " + datos.getRol() + " no existe en la base de datos"));

        // 4. Se cambia el rol y se guarda de inmediato.
        usuario.setRol(rol);
        Usuario usuarioGuardado = usuarioRepository.saveAndFlush(usuario);

        return new UsuarioResponse(usuarioGuardado.getIdUsuario(), usuarioGuardado.getNombre(),
                usuarioGuardado.getDocumento(), usuarioGuardado.getCorreo(), usuarioGuardado.getTelefono(),
                usuarioGuardado.getRol().getNombre(), usuarioGuardado.getEstado());
    }

    // Convierte la entidad Rol en el DTO de respuesta, con sus permisos
    private RolResponse convertirRol(Rol rol) {
        List<PermisoResponse> permisos = new ArrayList<>();
        for (Permiso permiso : rol.getPermisos()) {
            permisos.add(convertirPermiso(permiso));
        }
        return new RolResponse(rol.getIdRol(), rol.getNombre(), rol.getDescripcion(), permisos);
    }

    // Convierte la entidad Permiso en el DTO de respuesta
    private PermisoResponse convertirPermiso(Permiso permiso) {
        return new PermisoResponse(permiso.getIdPermiso(), permiso.getNombre(), permiso.getDescripcion());
    }
}