package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.model.MembresiaActivada;
import com.mycompany.imperiumcross.model.Persona;

import java.util.List;
import java.util.Optional;

public interface MembresiaActivadaService {

    List<MembresiaActivada> listarPorCliente(Persona cliente);

    MembresiaActivada obtenerMembresiaActual(Persona cliente);

    boolean estaVigente(MembresiaActivada membresia);

    long diasRestantes(MembresiaActivada membresia);

    MembresiaActivada guardar(MembresiaActivada m);

    Optional<MembresiaActivada> buscarPorId(Integer id);

    List<MembresiaActivada> buscarHistorial(Persona cliente);

    boolean clienteTieneMembresiaActiva(Persona cliente);

    MembresiaActivada obtenerActivaPorCliente(Persona cliente);

    void eliminar(Integer id);

}
