package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.model.CategoriaProducto;
import com.mycompany.imperiumcross.repository.CategoriaProductoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategoriaProductoServiceImpl implements CategoriaProductoService {

    private final CategoriaProductoRepository repo;

    public CategoriaProductoServiceImpl(CategoriaProductoRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<CategoriaProducto> listarTodos() {
        return repo.findAll();
    }

    @Override
    public Optional<CategoriaProducto> buscarPorId(Integer id) {
        return repo.findById(id);
    }

    @Override
    public CategoriaProducto guardar(CategoriaProducto categoria) {
        return repo.save(categoria);
    }

    @Override
    public void eliminar(Integer id) {
        repo.deleteById(id);
    }
}
