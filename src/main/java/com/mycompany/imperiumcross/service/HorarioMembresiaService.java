package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.model.HorarioMembresia;
import java.util.List;
import java.util.Optional;

public interface HorarioMembresiaService {

    List<HorarioMembresia> listarTodos();

    Optional<HorarioMembresia> buscarPorId(Integer id);

    HorarioMembresia guardar(HorarioMembresia horario);

    void eliminar(Integer id);

    List<HorarioMembresia> listarActivos();
}
