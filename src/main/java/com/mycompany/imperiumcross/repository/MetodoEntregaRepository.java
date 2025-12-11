package com.mycompany.imperiumcross.repository;

import com.mycompany.imperiumcross.model.MetodoEntrega;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MetodoEntregaRepository extends JpaRepository<MetodoEntrega, Integer> {

    Optional<MetodoEntrega> findByTipoEntregaIgnoreCase(String tipoEntrega);
}
