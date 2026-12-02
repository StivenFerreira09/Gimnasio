package com.gimnasio.autenticacion.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gimnasio.autenticacion.entity.TipoToken;
import com.gimnasio.autenticacion.entity.TokenContrasena;

// Acceso a la tabla token_contrasena
public interface TokenContrasenaRepository extends JpaRepository<TokenContrasena, Long> {

    // Busca un token por su hash y su tipo.
    // Se usa cuando el usuario abre el enlace para crear su contraseña
    Optional<TokenContrasena> findByTokenHashAndTipo(String tokenHash, TipoToken tipo);

    // Trae el token más reciente sin usar de un usuario
    // Se usa para validar el código de recuperación que escribe el usuario
    Optional<TokenContrasena> findFirstByUsuario_IdUsuarioAndTipoAndFechaUsoIsNullOrderByFechaCreacionDesc(
            Long idUsuario, TipoToken tipo);

    // Trae todos los tokens sin usar de un usuario
    // Se usa para invalidar los anteriores cuando se genera uno nuevo
    List<TokenContrasena> findByUsuario_IdUsuarioAndTipoAndFechaUsoIsNull(Long idUsuario, TipoToken tipo);
}