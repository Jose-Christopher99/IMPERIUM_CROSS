package com.mycompany.imperiumcross.repository;

import com.mycompany.imperiumcross.model.HorarioMembresia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HorarioMembresiaRepository extends JpaRepository<HorarioMembresia, Integer> {

    List<HorarioMembresia> findByEstadoTrue();
}
