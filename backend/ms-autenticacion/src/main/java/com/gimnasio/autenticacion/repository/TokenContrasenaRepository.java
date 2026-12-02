package com.gimnasio.autenticacion.repository;

import com.gimnasio.autenticacion.entity.TipoToken;
import com.gimnasio.autenticacion.entity.TokenContrasena;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TokenContrasenaRepository extends JpaRepository<TokenContrasena, Long> {

    // Enlace de creación: se busca por el hash del token que llega en el enlace
    Optional<TokenContrasena> findByTokenHashAndTipo(String tokenHash, TipoToken tipo);

    // Código de recuperación más reciente sin usar de un usuario
    Optional<TokenContrasena> findFirstByUsuario_IdAndTipoAndFechaUsoIsNullOrderByFechaCreacionDesc(Long idUsuario,
            TipoToken tipo);

    // Tokens sin usar de un tipo, para invalidarlos cuando se genera uno nuevo
    List<TokenContrasena> findByUsuario_IdAndTipoAndFechaUsoIsNull(Long idUsuario, TipoToken tipo);
}