package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.model.CategoriaProducto;

import java.util.List;
import java.util.Optional;

public interface CategoriaProductoService {

    List<CategoriaProducto> listarTodos();

    Optional<CategoriaProducto> buscarPorId(Integer id);

    CategoriaProducto guardar(CategoriaProducto categoria);

    void eliminar(Integer id);
}
