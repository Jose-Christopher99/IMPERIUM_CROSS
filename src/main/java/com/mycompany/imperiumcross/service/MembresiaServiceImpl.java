package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.model.Membresia;
import com.mycompany.imperiumcross.repository.MembresiaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MembresiaServiceImpl implements MembresiaService {

    @Autowired
    private MembresiaRepository membresiaRepository;

    @Override
    public List<Membresia> listarTodos() {
        return membresiaRepository.findAll();
    }

    @Override
    public List<Membresia> listarActivas() {
        return membresiaRepository.findByEstadoTrue();
    }

    @Override
    public Optional<Membresia> buscarPorId(Integer id) {
        return membresiaRepository.findById(id);
    }

    @Override
    public Membresia guardar(Membresia membresia) {
        return membresiaRepository.save(membresia);
    }

    @Override
    public void eliminar(Integer id) {
        membresiaRepository.deleteById(id);
    }
}
