package com.mycompany.imperiumcross.repository;

import com.mycompany.imperiumcross.model.Membresia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MembresiaRepository extends JpaRepository<Membresia, Integer> {
    List<Membresia> findByEstadoTrue();
}
