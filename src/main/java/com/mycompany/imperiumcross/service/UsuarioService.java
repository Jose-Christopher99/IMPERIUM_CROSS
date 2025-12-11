package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.model.Usuarios;
import java.util.List;
import java.util.Optional;

public interface UsuarioService {

    List<Usuarios> listarUsuarios();

    List<Usuarios> listarTodos();

    Optional<Usuarios> buscarPorId(Integer idUsuario);

    Optional<Usuarios> buscarPorCorreo(String correo);

    Usuarios guardar(Usuarios usuario);

    void eliminar(Integer idUsuario);

    List<Usuarios> listarPorRol(String rol);
}
