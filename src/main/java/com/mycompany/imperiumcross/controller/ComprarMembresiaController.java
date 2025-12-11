package com.mycompany.imperiumcross.controller;

import com.mycompany.imperiumcross.model.*;
import com.mycompany.imperiumcross.repository.HorarioMembresiaRepository;
import com.mycompany.imperiumcross.repository.MetodoPagoRepository;
import com.mycompany.imperiumcross.service.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
@RequestMapping("/planes")
public class ComprarMembresiaController {

    @Autowired
    private MembresiaService membresiaService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private OrdenVentaService ordenVentaService;

    @Autowired
    private MembresiaActivadaService membresiaActivadaService;

    @Autowired
    private MetodoPagoRepository metodoPagoRepository;

    @Autowired
    private HorarioMembresiaRepository horarioRepo;

    // MOSTRAR PANTALLA DE COMPRA DE UN PLAN
    @GetMapping("/comprar/{id}")
    public String mostrarCompra(
            @PathVariable Integer id,
            Model model) {

        Membresia plan = membresiaService.buscarPorId(id)
                .orElseThrow(() -> new RuntimeException("Membresía no encontrada"));

        model.addAttribute("plan", plan);

        // AHORA CARGA TODOS LOS HORARIOS DISPONIBLES
        model.addAttribute("horarios", horarioRepo.findByEstadoTrue());

        return "user/comprar-membresia";
    }

    // SIMULACIÓN DE PAGO
    @PostMapping("/pago")
    public String mostrarSimulacionPago(
            @RequestParam Integer idMembresia,
            @RequestParam Integer idMetodoPago,
            @RequestParam Integer idHorario,
            Model model) {

        model.addAttribute("idMembresia", idMembresia);
        model.addAttribute("idMetodoPago", idMetodoPago);
        model.addAttribute("idHorario", idHorario);

        MetodoPago mp = metodoPagoRepository.findById(idMetodoPago)
                .orElseThrow(() -> new RuntimeException("Método de pago no encontrado"));
        model.addAttribute("metodoPago", mp.getNombreMetodo());

        return "user/pago-simulado";
    }

    // CONFIRMAR PAGO Y PROCESAR ORDEN
    @PostMapping("/confirmar-pago")
    public String confirmarPago(
            @RequestParam Integer idMembresia,
            @RequestParam Integer idMetodoPago,
            @RequestParam Integer idHorario,
            Authentication auth) {

        procesarOrden(idMembresia, idMetodoPago, idHorario, auth);

        return "redirect:/mi-membresia";
    }

    // MÉTODO PRIVADO COMPLETO (ORDEN + ACTIVACIÓN)
    private void procesarOrden(Integer idMembresia, Integer idMetodoPago, Integer idHorario, Authentication auth) {

        // Usuario logueado
        Usuarios usuario = usuarioService.buscarPorCorreo(auth.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        Persona cliente = usuario.getPersona();

        // Membresía
        Membresia membresia = membresiaService.buscarPorId(idMembresia)
                .orElseThrow(() -> new RuntimeException("Membresía no encontrada"));

        // Método pago
        MetodoPago metodo = metodoPagoRepository.findById(idMetodoPago)
                .orElseThrow(() -> new RuntimeException("Método de pago no válido"));

        // Horario elegido
        HorarioMembresia horario = horarioRepo.findById(idHorario)
                .orElseThrow(() -> new RuntimeException("Horario no válido"));

        // Registrar ORDEN DE VENTA
        OrdenVenta orden = new OrdenVenta();
        orden.setCliente(cliente);
        orden.setFechaVenta(LocalDate.now());
        orden.setMontoTotal(membresia.getPrecioMembresia());
        orden.setMetodoPago(metodo);
        ordenVentaService.guardar(orden);

        // Registrar MEMBRESÍA ACTIVADA
        MembresiaActivada activada = new MembresiaActivada();
        activada.setCliente(cliente);
        activada.setMembresia(membresia);
        activada.setHorarioMembresia(horario);
        activada.setOrdenVenta(orden);
        activada.setFechaInicio(LocalDate.now());
        activada.setFechaFin(LocalDate.now().plusDays(membresia.getDuracionDias()));
        activada.setEstado(true);

        membresiaActivadaService.guardar(activada);
    }

}
