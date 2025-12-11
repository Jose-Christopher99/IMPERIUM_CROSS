package com.mycompany.imperiumcross.controller;

import com.mycompany.imperiumcross.model.MembresiaActivada;
import com.mycompany.imperiumcross.model.Persona;
import com.mycompany.imperiumcross.model.Usuarios;
import com.mycompany.imperiumcross.service.MembresiaActivadaService;
import com.mycompany.imperiumcross.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

@Controller
public class MisReservasController {

    private final MembresiaActivadaService membresiaActivadaService;
    private final UsuarioService usuarioService;

    @Autowired
    public MisReservasController(MembresiaActivadaService membresiaActivadaService,
                                 UsuarioService usuarioService) {
        this.membresiaActivadaService = membresiaActivadaService;
        this.usuarioService = usuarioService;
    }

@GetMapping("/mis-reservas")
public String mostrarMisReservas(Authentication auth, Model model) {
    String correo = auth.getName();
    Usuarios usuario = usuarioService.buscarPorCorreo(correo)
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado con correo: " + correo));

    Persona cliente = usuario.getPersona();
    List<MembresiaActivada> reservas = membresiaActivadaService.listarPorCliente(cliente);
    model.addAttribute("usuario", usuario);

    model.addAttribute("reservas", reservas);

    return "user/mis-reservas";
}

}
