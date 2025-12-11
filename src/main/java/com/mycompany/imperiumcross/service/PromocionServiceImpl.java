package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.model.Promocion;
import com.mycompany.imperiumcross.repository.PromocionRepository;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.time.LocalDate;

@Service
public class PromocionServiceImpl implements PromocionService {

    private final PromocionRepository repo;

    public PromocionServiceImpl(PromocionRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<Promocion> listarTodos() {
        return repo.findAll();
    }

    @Override
    public Optional<Promocion> buscarPorId(Integer id) {
        return repo.findById(id);
    }

    @Override
    public Promocion guardar(Promocion p) {
        return repo.save(p);
    }

    @Override
    public void eliminar(Integer id) {
        repo.deleteById(id);
    }

    @Override
    public void actualizarEstadosAutomaticamente() {

        LocalDate hoy = LocalDate.now();

        List<Promocion> lista = repo.findAll();

        for (Promocion p : lista) {

            boolean activoPrevio = Boolean.TRUE.equals(p.getEstado());
            boolean activoAhora;

            if (hoy.isBefore(p.getFechaInicio())) {
                activoAhora = false;

            } else if (hoy.isAfter(p.getFechaFin())) {
                activoAhora = false;

            } else {
                activoAhora = true;
            }

            if (activoAhora != activoPrevio) {
                p.setEstado(activoAhora);
                repo.save(p);
            }
        }
    }

}
