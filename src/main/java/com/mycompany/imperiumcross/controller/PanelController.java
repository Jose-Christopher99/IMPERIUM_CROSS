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

@Controller
public class PanelController {

    private final UsuarioService usuarioService;
    private final MembresiaActivadaService membresiaService;

    @Autowired
    public PanelController(UsuarioService usuarioService,
                           MembresiaActivadaService membresiaService) {
        this.usuarioService = usuarioService;
        this.membresiaService = membresiaService;
    }

    @GetMapping("/panel")
    public String mostrarPanelUsuario(Authentication auth, Model model) {

        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }

        String correo = auth.getName();
        Usuarios usuario = usuarioService.buscarPorCorreo(correo)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado: " + correo));

        model.addAttribute("usuario", usuario);

        Persona persona = usuario.getPersona();

        if (persona == null) {
            model.addAttribute("membresia", null);
            model.addAttribute("vigente", false);
            model.addAttribute("pausada", false);
            model.addAttribute("diasRestantes", 0);
            return "user/panel";
        }

        MembresiaActivada activa = membresiaService.obtenerMembresiaActual(persona);

        long diasRestantes = 0;
        boolean vigente = false;
        boolean pausada = false;

        if (activa != null) {

            vigente = membresiaService.estaVigente(activa);

            pausada = (activa.getFechaPausa() != null);

            diasRestantes = membresiaService.diasRestantes(activa);
        }

        model.addAttribute("membresia", activa);
        model.addAttribute("vigente", vigente);
        model.addAttribute("pausada", pausada);
        model.addAttribute("diasRestantes", diasRestantes);

        return "user/panel";
    }

}
