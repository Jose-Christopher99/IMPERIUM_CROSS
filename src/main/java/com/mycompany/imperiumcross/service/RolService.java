package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.model.Roles;
import java.util.List;
import java.util.Optional;

public interface RolService {

    List<Roles> listarRoles();

    Optional<Roles> buscarPorId(Integer idRol);

    Roles guardar(Roles rol);
}
