package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.model.Membresia;
import java.util.List;
import java.util.Optional;

public interface MembresiaService {

    List<Membresia> listarTodos();

    List<Membresia> listarActivas();

    Optional<Membresia> buscarPorId(Integer id);

    Membresia guardar(Membresia membresia);

    void eliminar(Integer id);
}
