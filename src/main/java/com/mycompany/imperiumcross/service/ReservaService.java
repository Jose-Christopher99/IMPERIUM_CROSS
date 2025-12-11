package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.model.ClaseProgramada;
import com.mycompany.imperiumcross.model.Reserva;
import com.mycompany.imperiumcross.model.Usuarios;

import java.util.List;
import java.util.Optional;

public interface ReservaService {

    Optional<Reserva> buscarPorUsuarioYClase(Usuarios usuario, ClaseProgramada clase);

    List<Reserva> listarPorClase(ClaseProgramada clase);

    Reserva guardar(Reserva reserva);

    void eliminar(Long id);

    List<Reserva> buscarPorUsuario(Usuarios usuario);

    Optional<Reserva> buscarPorId(Long id);

}
