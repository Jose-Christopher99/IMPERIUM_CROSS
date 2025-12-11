package com.mycompany.imperiumcross.repository;

import com.mycompany.imperiumcross.model.Roles;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RolRepository extends JpaRepository<Roles, Integer> {
    Roles findByNombreRol(String nombreRol);
}
