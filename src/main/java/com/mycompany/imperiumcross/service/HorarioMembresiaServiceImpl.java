package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.model.HorarioMembresia;
import com.mycompany.imperiumcross.repository.HorarioMembresiaRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class HorarioMembresiaServiceImpl implements HorarioMembresiaService {

    private final HorarioMembresiaRepository horarioMembresiaRepository;

    public HorarioMembresiaServiceImpl(HorarioMembresiaRepository horarioMembresiaRepository) {
        this.horarioMembresiaRepository = horarioMembresiaRepository;
    }

    @Override
    public List<HorarioMembresia> listarTodos() {
        return horarioMembresiaRepository.findAll();
    }

    @Override
    public Optional<HorarioMembresia> buscarPorId(Integer id) {
        return horarioMembresiaRepository.findById(id);
    }

    @Override
    public HorarioMembresia guardar(HorarioMembresia horario) {
        return horarioMembresiaRepository.save(horario);
    }

    @Override
    public void eliminar(Integer id) {
        horarioMembresiaRepository.deleteById(id);
    }

    @Override
    public List<HorarioMembresia> listarActivos() {
        return horarioMembresiaRepository.findByEstadoTrue();
    }
}
