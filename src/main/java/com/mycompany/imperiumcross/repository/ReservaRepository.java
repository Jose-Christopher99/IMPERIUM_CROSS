package com.mycompany.imperiumcross.repository;

import com.mycompany.imperiumcross.model.Reserva;
import com.mycompany.imperiumcross.model.ClaseProgramada;
import com.mycompany.imperiumcross.model.Usuarios;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    Optional<Reserva> findByUsuarioAndClase(Usuarios usuario, ClaseProgramada clase);

    List<Reserva> findByClase(ClaseProgramada clase);

    List<Reserva> findByUsuario(Usuarios usuario);
    
}
