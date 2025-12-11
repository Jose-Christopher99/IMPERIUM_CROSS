package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.model.MembresiaActivada;
import com.mycompany.imperiumcross.model.Persona;
import com.mycompany.imperiumcross.repository.MembresiaActivadaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class MembresiaActivadaServiceImpl implements MembresiaActivadaService {

    @Autowired
    private MembresiaActivadaRepository repository;

    @Override
    public List<MembresiaActivada> listarPorCliente(Persona cliente) {
        return repository.findByCliente(cliente);
    }

    @Override
    public MembresiaActivada obtenerMembresiaActual(Persona cliente) {
        List<MembresiaActivada> lista = repository.findByClienteOrderByFechaInicioDesc(cliente);
        if (lista == null || lista.isEmpty()) {
            return null;
        }

        for (MembresiaActivada m : lista) {
            if (m.getFechaPausa() != null) {
                return m;
            }
            if (m.getFechaFin() != null && !m.getFechaFin().isBefore(LocalDate.now())) {
                return m;
            }
        }

        return null;
    }

    @Override
    public boolean estaVigente(MembresiaActivada membresia) {
        if (membresia == null || membresia.getFechaFin() == null) {
            return false;
        }
        return membresia.getFechaFin().isAfter(LocalDate.now());
    }

    @Override
    public long diasRestantes(MembresiaActivada membresia) {
        if (membresia == null || membresia.getFechaFin() == null) {
            return 0;
        }
        if (membresia.getFechaFin().isBefore(LocalDate.now())) {
            return 0;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), membresia.getFechaFin());
    }

    @Override
    public MembresiaActivada guardar(MembresiaActivada m) {
        return repository.save(m);
    }

    @Override
    public Optional<MembresiaActivada> buscarPorId(Integer id) {
        return repository.findById(id);
    }

    @Override
    public List<MembresiaActivada> buscarHistorial(Persona cliente) {
        return repository.findByClienteOrderByFechaInicioDesc(cliente);
    }

    @Override
    public boolean clienteTieneMembresiaActiva(Persona cliente) {
        MembresiaActivada actual = obtenerMembresiaActual(cliente);
        return actual != null && estaVigente(actual);
    }

    @Override
    public MembresiaActivada obtenerActivaPorCliente(Persona cliente) {
        return obtenerMembresiaActual(cliente);
    }

    @Override
    public void eliminar(Integer id) {
        repository.deleteById(id);
    }
}
