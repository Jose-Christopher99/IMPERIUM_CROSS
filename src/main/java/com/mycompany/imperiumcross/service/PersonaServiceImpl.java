package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.model.Persona;
import com.mycompany.imperiumcross.model.Usuarios;
import com.mycompany.imperiumcross.repository.PersonaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PersonaServiceImpl implements PersonaService {

    private final PersonaRepository personaRepository;
    private final UsuarioService usuarioService;

    @Autowired
    public PersonaServiceImpl(PersonaRepository personaRepository, UsuarioService usuarioService) {
        this.personaRepository = personaRepository;
        this.usuarioService = usuarioService;
    }

    @Override
    public List<Persona> listarTodas() {
        return personaRepository.findAll();
    }

    @Override
    public Optional<Persona> buscarPorId(Integer idPersona) {
        return personaRepository.findById(idPersona);
    }

    @Override
    public Persona guardar(Persona persona) {
        return personaRepository.save(persona);
    }

    @Override
    public void eliminar(Integer idPersona) {
        personaRepository.deleteById(idPersona);
    }

    @Override
    public Persona obtenerClienteActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String correo = auth.getName();

        Usuarios user = usuarioService.buscarPorCorreo(correo)
                .orElseThrow(() -> new RuntimeException("No se encontró el usuario actual"));

        return user.getPersona();
    }
}
