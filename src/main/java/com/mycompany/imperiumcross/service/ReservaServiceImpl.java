package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.model.ClaseProgramada;
import com.mycompany.imperiumcross.model.Reserva;
import com.mycompany.imperiumcross.model.Usuarios;
import com.mycompany.imperiumcross.repository.ReservaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ReservaServiceImpl implements ReservaService {

    private final ReservaRepository repo;

    public ReservaServiceImpl(ReservaRepository repo) {
        this.repo = repo;
    }

    @Override
    public Optional<Reserva> buscarPorUsuarioYClase(Usuarios usuario, ClaseProgramada clase) {
        return repo.findByUsuarioAndClase(usuario, clase);
    }

    @Override
    public List<Reserva> listarPorClase(ClaseProgramada clase) {
        return repo.findByClase(clase);
    }

    @Override
    public List<Reserva> buscarPorUsuario(Usuarios usuario) {
        return repo.findByUsuario(usuario);
    }

    @Override
    public Reserva guardar(Reserva reserva) {
        return repo.save(reserva);
    }

    @Override
    public void eliminar(Long id) {
        repo.deleteById(id);
    }

    @Override
    public Optional<Reserva> buscarPorId(Long id) {
        return repo.findById(id);
    }

}
