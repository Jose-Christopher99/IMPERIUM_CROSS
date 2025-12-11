package com.mycompany.imperiumcross.repository;

import com.mycompany.imperiumcross.model.MetodoPago;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MetodoPagoRepository extends JpaRepository<MetodoPago, Integer> {

    Optional<MetodoPago> findByNombreMetodoIgnoreCase(String nombreMetodo);
    
}
