package com.gimnasio.autenticacion.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

import com.gimnasio.autenticacion.dto.ActualizarPermisosRequest;
import com.gimnasio.autenticacion.dto.CambiarRolRequest;
import com.gimnasio.autenticacion.dto.RolResponse;
import com.gimnasio.autenticacion.dto.UsuarioResponse;
import com.gimnasio.autenticacion.entity.EstadoUsuario;
import com.gimnasio.autenticacion.entity.NombreRol;
import com.gimnasio.autenticacion.entity.Permiso;
import com.gimnasio.autenticacion.entity.Rol;
import com.gimnasio.autenticacion.entity.Usuario;
import com.gimnasio.autenticacion.exception.CambioRolPropioException;
import com.gimnasio.autenticacion.exception.PermisoExclusivoException;
import com.gimnasio.autenticacion.exception.RecursoNoEncontradoException;
import com.gimnasio.autenticacion.repository.PermisoRepository;
import com.gimnasio.autenticacion.repository.RolRepository;
import com.gimnasio.autenticacion.repository.UsuarioRepository;

// Pruebas de roles y permisos (RF-37): permisos exclusivos del Administrador
// y cambio de rol de un usuario. Los repositorios son simulados.
class RolServiceTest {

    // Permisos de la base: 1 y 2 son exclusivos del Administrador
    private final Permiso rolPermisoAdministrar = new Permiso(1L, "ROL_PERMISO_ADMINISTRAR", "Administrar roles");
    private final Permiso usuarioAdministrativo = new Permiso(2L, "USUARIO_ADMINISTRATIVO_REGISTRAR",
            "Registrar administrativos");
    private final Permiso clienteRegistrar = new Permiso(3L, "CLIENTE_REGISTRAR", "Registrar clientes");
    private final Permiso clienteConsultar = new Permiso(4L, "CLIENTE_CONSULTAR", "Consultar clientes");

    private RolRepository rolRepository;
    private PermisoRepository permisoRepository;
    private UsuarioRepository usuarioRepository;
    private RolService rolService;

    @BeforeEach
    void preparar() {
        rolRepository = mock(RolRepository.class);
        permisoRepository = mock(PermisoRepository.class);
        usuarioRepository = mock(UsuarioRepository.class);
        rolService = new RolService(rolRepository, permisoRepository, usuarioRepository);

        for (Permiso permiso : List.of(rolPermisoAdministrar, usuarioAdministrativo, clienteRegistrar,
                clienteConsultar)) {
            when(permisoRepository.findById(permiso.getIdPermiso())).thenReturn(Optional.of(permiso));
        }
        // Al guardar se devuelve el mismo rol
        when(rolRepository.save(any(Rol.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
    }

    // ---------- Permisos de un rol ----------

    @Test
    void recepcionistaRecibeLosPermisosSinRepetidos() {
        Rol recepcionista = crearRol(2L, NombreRol.Recepcionista);
        when(rolRepository.findById(2L)).thenReturn(Optional.of(recepcionista));

        RolResponse respuesta = rolService.actualizarPermisos(2L, new ActualizarPermisosRequest(List.of(3L, 4L, 3L)));

        assertEquals(2, respuesta.getPermisos().size());
        assertEquals("CLIENTE_REGISTRAR", respuesta.getPermisos().get(0).getNombre());
        assertEquals("CLIENTE_CONSULTAR", respuesta.getPermisos().get(1).getNombre());
    }

    @Test
    void alAdministradorNoSeLeQuitaUnPermisoExclusivo() {
        Rol administrador = crearRol(1L, NombreRol.Administrador);
        when(rolRepository.findById(1L)).thenReturn(Optional.of(administrador));

        // Falta USUARIO_ADMINISTRATIVO_REGISTRAR (id 2)
        assertThrows(PermisoExclusivoException.class,
                () -> rolService.actualizarPermisos(1L, new ActualizarPermisosRequest(List.of(1L, 3L))));
        verify(rolRepository, never()).save(any(Rol.class));
    }

    @Test
    void unPermisoExclusivoNoSeAsignaAOtroRol() {
        Rol recepcionista = crearRol(2L, NombreRol.Recepcionista);
        when(rolRepository.findById(2L)).thenReturn(Optional.of(recepcionista));

        assertThrows(PermisoExclusivoException.class,
                () -> rolService.actualizarPermisos(2L, new ActualizarPermisosRequest(List.of(3L, 1L))));
        verify(rolRepository, never()).save(any(Rol.class));
    }

    @Test
    void administradorConservaSusExclusivos() {
        Rol administrador = crearRol(1L, NombreRol.Administrador);
        when(rolRepository.findById(1L)).thenReturn(Optional.of(administrador));

        RolResponse respuesta = rolService.actualizarPermisos(1L,
                new ActualizarPermisosRequest(List.of(1L, 2L, 4L)));

        assertEquals(3, respuesta.getPermisos().size());
    }

    @Test
    void permisoInexistenteNoSeAsigna() {
        when(rolRepository.findById(2L)).thenReturn(Optional.of(crearRol(2L, NombreRol.Recepcionista)));
        when(permisoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class,
                () -> rolService.actualizarPermisos(2L, new ActualizarPermisosRequest(List.of(99L))));
    }

    // ---------- Cambiar el rol de un usuario ----------

    @Test
    void nadiePuedeCambiarSuPropioRol() {
        // El token es del usuario 5 y se intenta cambiar el rol del usuario 5
        assertThrows(CambioRolPropioException.class,
                () -> rolService.cambiarRolUsuario(5L, new CambiarRolRequest(NombreRol.Recepcionista), token("5")));
        verify(usuarioRepository, never()).saveAndFlush(any(Usuario.class));
    }

    @Test
    void administradorCambiaElRolDeOtroUsuario() {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(8L);
        usuario.setRol(crearRol(2L, NombreRol.Recepcionista));
        usuario.setCorreo("laura@gimnasio.com");
        usuario.setNombre("Laura Gómez");
        usuario.setDocumento("1075000000");
        usuario.setEstado(EstadoUsuario.Activo);
        when(usuarioRepository.findById(8L)).thenReturn(Optional.of(usuario));
        when(rolRepository.findByNombre(NombreRol.Administrador))
                .thenReturn(Optional.of(crearRol(1L, NombreRol.Administrador)));
        when(usuarioRepository.saveAndFlush(any(Usuario.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        UsuarioResponse respuesta = rolService.cambiarRolUsuario(8L,
                new CambiarRolRequest(NombreRol.Administrador), token("5"));

        assertEquals(NombreRol.Administrador, respuesta.getRol());
        verify(usuarioRepository).saveAndFlush(usuario);
    }

    // ---------- Ayudas ----------

    // Rol sin permisos; la lista se puede modificar
    private Rol crearRol(Long id, NombreRol nombre) {
        return new Rol(id, nombre, nombre.name(), new ArrayList<>());
    }

    // Token del administrador que hace el cambio
    private Jwt token(String idUsuario) {
        return Jwt.withTokenValue("token-prueba").header("alg", "HS256")
                .subject(idUsuario).claim("rol", "Administrador").build();
    }
}