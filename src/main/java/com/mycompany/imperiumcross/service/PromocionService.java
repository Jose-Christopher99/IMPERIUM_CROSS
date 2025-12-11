package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.model.Promocion;
import java.util.List;
import java.util.Optional;

public interface PromocionService {

    List<Promocion> listarTodos();

    Optional<Promocion> buscarPorId(Integer id);

    Promocion guardar(Promocion p);

    void eliminar(Integer id);

    void actualizarEstadosAutomaticamente();
}
