package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.model.Usuarios;
import com.mycompany.imperiumcross.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public List<Usuarios> listarUsuarios() {
        return usuarioRepository.findAll();
    }

    @Override
    public List<Usuarios> listarTodos() {
        return usuarioRepository.findAll();
    }

    @Override
    public Optional<Usuarios> buscarPorId(Integer idUsuario) {
        return usuarioRepository.findById(idUsuario);
    }

    @Override
    public Optional<Usuarios> buscarPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo);
    }

    @Override
    public Usuarios guardar(Usuarios usuario) {
        return usuarioRepository.save(usuario);
    }

    @Override
    public void eliminar(Integer idUsuario) {
        usuarioRepository.deleteById(idUsuario);
    }

    @Override
    public List<Usuarios> listarPorRol(String rol) {
        return usuarioRepository.findByRolNombreRol(rol);
    }
}
