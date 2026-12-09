package com.gimnasio.ms_membresias.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.gimnasio.ms_membresias.entity.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {} // SOLO lecturas