package com.mycompany.imperiumcross.repository;

import com.mycompany.imperiumcross.model.Persona;
import com.mycompany.imperiumcross.model.Usuarios;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuarios, Integer> {
    Optional<Usuarios> findByCorreo(String correo);
    Optional<Usuarios> findByPersona(Persona persona); 
    List<Usuarios> findByRolNombreRol(String nombreRol);
    boolean existsByCorreo (String correo);
}
