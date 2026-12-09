package com.gimnasio.ms_membresias.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.gimnasio.ms_membresias.entity.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {} // SOLO lecturas
