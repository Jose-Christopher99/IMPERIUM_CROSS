package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.model.ClaseProgramada;
import com.mycompany.imperiumcross.repository.ClaseProgramadaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ClaseProgramadaServiceImpl implements ClaseProgramadaService {

    @Autowired
    private ClaseProgramadaRepository repo;

    @Override
    public List<ClaseProgramada> listarTodas() {
        return repo.findAll();
    }

    @Override
    public List<ClaseProgramada> listarPorFecha(LocalDate fecha) {
        return repo.findByFecha(fecha);
    }

    @Override
    public ClaseProgramada guardar(ClaseProgramada clase) {
        return repo.save(clase);
    }

    @Override
    public void eliminar(Long id) {
        repo.deleteById(id);
    }

    @Override
    public ClaseProgramada buscarPorId(Long id) {
        return repo.findById(id).orElse(null);
    }

    @Override
    public List<ClaseProgramada> listarActivas() {
        return repo.findByEstadoTrue();
    }

    @Override
    public List<ClaseProgramada> listarSemanaActual() {
        LocalDate hoy = LocalDate.now();
        LocalDate inicioSemana = hoy.with(java.time.DayOfWeek.MONDAY);
        LocalDate finSemana = hoy.with(java.time.DayOfWeek.SUNDAY);

        return repo.findClasesSemana(inicioSemana, finSemana);
    }

}
