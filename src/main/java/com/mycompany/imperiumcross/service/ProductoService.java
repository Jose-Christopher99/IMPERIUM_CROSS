package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.model.Producto;
import java.util.List;
import java.util.Optional;

public interface ProductoService {

    List<Producto> listarTodos();

    Optional<Producto> buscarPorId(Integer id);

    Producto guardar(Producto producto);

    void eliminar(Integer id);

    List<Producto> listarActivosConStock();

    List<Producto> listarDestacados();

}
