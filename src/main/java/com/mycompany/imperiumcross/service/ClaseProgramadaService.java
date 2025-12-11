package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.model.ClaseProgramada;

import java.time.LocalDate;
import java.util.List;

public interface ClaseProgramadaService {

    List<ClaseProgramada> listarTodas();

    List<ClaseProgramada> listarPorFecha(LocalDate fecha);

    ClaseProgramada guardar(ClaseProgramada clase);

    void eliminar(Long id);

    ClaseProgramada buscarPorId(Long id);

    List<ClaseProgramada> listarActivas();

    List<ClaseProgramada> listarSemanaActual();

}
