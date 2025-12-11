package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.model.Roles;
import com.mycompany.imperiumcross.repository.RolRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RolServiceImpl implements RolService {

    private final RolRepository rolRepository;

    @Autowired
    public RolServiceImpl(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
    }

    @Override
    public List<Roles> listarRoles() {
        return rolRepository.findAll();
    }

    @Override
    public Optional<Roles> buscarPorId(Integer idRol) {
        return rolRepository.findById(idRol);
    }

    @Override
    public Roles guardar(Roles rol) {
        return rolRepository.save(rol);
    }
}
