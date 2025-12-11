package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.model.Producto;
import com.mycompany.imperiumcross.repository.ProductoRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;

    @Autowired
    public ProductoServiceImpl(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    @Override
    public List<Producto> listarTodos() {
        return productoRepository.findAll();
    }

    @Override
    public Optional<Producto> buscarPorId(Integer id) {
        return productoRepository.findById(id);
    }

    @Override
    public Producto guardar(Producto producto) {
        return productoRepository.save(producto);
    }

    @Override
    public void eliminar(Integer id) {
        productoRepository.deleteById(id);
    }

    @Override
    public List<Producto> listarActivosConStock() {
        return productoRepository.findByEstadoTrueAndStockGreaterThan(0);
    }

    @Override
    public List<Producto> listarDestacados() {
        return productoRepository.findTop5ByEstadoTrueOrderByIdProductoDesc();
    }

}
