package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.model.Usuarios;
import com.mycompany.imperiumcross.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {

        Usuarios usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado con correo: " + correo));

        if (usuario.getRol() == null || usuario.getRol().getNombreRol() == null) {
            throw new UsernameNotFoundException("El usuario no tiene un rol asignado correctamente.");
        }

        String rolNombre = usuario.getRol().getNombreRol().toUpperCase();

        if (rolNombre.startsWith("ROLE_")) {
            rolNombre = rolNombre.substring(5);
        }

        if (rolNombre.equals("CLIENTE")) {
            rolNombre = "USER";
        }

        return User.builder()
                .username(usuario.getCorreo())
                .password(usuario.getContrasena())
                .roles(rolNombre)
                .build();

    }

}
