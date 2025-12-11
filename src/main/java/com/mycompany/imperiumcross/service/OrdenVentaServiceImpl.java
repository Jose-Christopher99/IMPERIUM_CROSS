package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.model.OrdenVenta;
import com.mycompany.imperiumcross.repository.OrdenVentaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

@Service
public class OrdenVentaServiceImpl implements OrdenVentaService {

    @Autowired
    private OrdenVentaRepository repo;

    @Override
    public OrdenVenta guardar(OrdenVenta orden) {
        return repo.save(orden);
    }

    @Override
    public List<OrdenVenta> listarTodos() {
        return repo.findAll();
    }

    @Override
    public Optional<OrdenVenta> buscarPorId(Integer idOrden) {
        return repo.findById(idOrden);
    }

    @Override
    public Page<OrdenVenta> paginar(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("idOrden").descending());
        return repo.findAll(pageable);
    }

}
