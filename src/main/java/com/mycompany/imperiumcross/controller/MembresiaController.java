package com.mycompany.imperiumcross.controller;

import com.mycompany.imperiumcross.model.*;
import com.mycompany.imperiumcross.repository.HorarioMembresiaRepository;
import com.mycompany.imperiumcross.service.MembresiaActivadaService;
import com.mycompany.imperiumcross.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/mi-membresia")
public class MembresiaController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private MembresiaActivadaService membresiaService;

    @Autowired
    private HorarioMembresiaRepository horarioRepo;

    // MOSTRAR PANTALLA DE MEMBRESÍA
    @GetMapping
public String mostrarMiMembresia(Authentication auth, Model model,
        @RequestParam(required = false) String err,
        @RequestParam(required = false) String ok) {

    if (auth == null || !auth.isAuthenticated()) {
        return "redirect:/login";
    }

    // Usuario logueado
    Usuarios usuario = usuarioService.buscarPorCorreo(auth.getName())
            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

    Persona cliente = usuario.getPersona();
    model.addAttribute("usuario", usuario);

    // Membresía activa
    MembresiaActivada actual = membresiaService.obtenerMembresiaActual(cliente);
    model.addAttribute("membresia", actual);

    boolean vigente = false;
    long diasRestantes = 0;

    if (actual != null) {
        vigente = membresiaService.estaVigente(actual);
        diasRestantes = membresiaService.diasRestantes(actual);

        // Historial
        List<MembresiaActivada> historial = membresiaService.buscarHistorial(cliente);
        model.addAttribute("historial", historial);

        // Horarios disponibles
        model.addAttribute("horarios", horarioRepo.findByEstadoTrue());
    }

    // Siempre presentes en el modelo
    model.addAttribute("vigente", vigente);
    model.addAttribute("diasRestantes", diasRestantes);

    // Mensajes
    model.addAttribute("err", err);
    model.addAttribute("ok", ok);

    return "user/membresia";
}

    // CANCELAR MEMBRESÍA
    @PostMapping("/cancelar")
    public String cancelar(@RequestParam Integer idMembresia, RedirectAttributes redirect) {

        MembresiaActivada m = membresiaService.buscarPorId(idMembresia)
                .orElseThrow(() -> new RuntimeException("Membresía no encontrada"));

        if (!m.isEstado()) {
            redirect.addFlashAttribute("err", "La membresía ya está inactiva.");
            return "redirect:/mi-membresia";
        }
        
        m.setEstado(false);
        m.setFechaFin(LocalDate.now());
        membresiaService.guardar(m);

        redirect.addFlashAttribute("ok", "Tu membresía ha sido cancelada exitosamente.");

        return "redirect:/mi-membresia";
    }

    // CAMBIAR HORARIO
    @PostMapping("/cambiar-horario")
    public String cambiarHorario(@RequestParam Integer idMembresia,
            @RequestParam Integer idHorario) {

        MembresiaActivada m = membresiaService.buscarPorId(idMembresia)
                .orElseThrow(() -> new RuntimeException("Membresía no encontrada"));

        boolean vigente = membresiaService.estaVigente(m);

        if (!m.isEstado()) {
            return "redirect:/mi-membresia?err=Membresía cancelada";
        }

        if (!vigente) {
            return "redirect:/mi-membresia?err=Membresía vencida";
        }

        HorarioMembresia horario = horarioRepo.findById(idHorario)
                .orElseThrow(() -> new RuntimeException("Horario no válido"));

        m.setHorarioMembresia(horario);
        membresiaService.guardar(m);

        return "redirect:/mi-membresia?ok=Horario actualizado";
    }

    // REDIRIGIR A RENOVACIÓN
    @GetMapping("/renovar/{id}")
    public String renovar(@PathVariable Integer id, Model model) {

        MembresiaActivada actual = membresiaService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("No existe membresía activa"));

        model.addAttribute("plan", actual.getMembresia());

        return "user/comprar-membresia";
    }

}
