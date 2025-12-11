package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.model.Persona;
import java.util.List;
import java.util.Optional;

public interface PersonaService {

    List<Persona> listarTodas();

    Optional<Persona> buscarPorId(Integer idPersona);

    Persona guardar(Persona persona);

    void eliminar(Integer idPersona);

    Persona obtenerClienteActual();
}
