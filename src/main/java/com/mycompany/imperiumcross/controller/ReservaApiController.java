package com.mycompany.imperiumcross.controller;

import com.mycompany.imperiumcross.model.*;
import com.mycompany.imperiumcross.dto.*;
import com.mycompany.imperiumcross.service.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/reservas")
public class ReservaApiController {

    private final ReservaService reservaService;
    private final UsuarioService usuarioService;
    private final ClaseProgramadaService claseService;
    private final MembresiaActivadaService membresiaService;

    public ReservaApiController(ReservaService reservaService,
            UsuarioService usuarioService,
            ClaseProgramadaService claseService,
            MembresiaActivadaService membresiaService) {
        this.reservaService = reservaService;
        this.usuarioService = usuarioService;
        this.claseService = claseService;
        this.membresiaService = membresiaService;
    }

    // Verificar si ya reservó

    @GetMapping("/estado/{idClase}")
    public boolean estadoReserva(Authentication auth, @PathVariable Long idClase) {

        String correo = auth.getName();
        Usuarios usuario = usuarioService.buscarPorCorreo(correo).orElse(null);

        // Clase ya NO es Optional
        ClaseProgramada clase = claseService.buscarPorId(idClase);

        if (usuario == null || clase == null) {
            return false;
        }

        return reservaService.buscarPorUsuarioYClase(usuario, clase).isPresent();
    }

    // Crear reserva
    @PostMapping("/crear/{idClase}")
    public String crearReserva(Authentication auth, @PathVariable Long idClase) {

        String correo = auth.getName();
        Usuarios usuario = usuarioService.buscarPorCorreo(correo).orElse(null);

        ClaseProgramada clase = claseService.buscarPorId(idClase);

        if (usuario == null || clase == null) {
            return "ERROR";
        }

        boolean tieneMembresia = membresiaService.clienteTieneMembresiaActiva(usuario.getPersona());
        if (!tieneMembresia) {
            return "SIN_MEMBRESIA";
        }

        if (reservaService.buscarPorUsuarioYClase(usuario, clase).isPresent()) {
            return "YA_RESERVADA";
        }

        int reservasActuales = reservaService.listarPorClase(clase).size();
        if (reservasActuales >= clase.getCapacidad()) {
            return "SIN_CUPOS";
        }

        Reserva r = new Reserva(LocalDateTime.now(), clase, usuario);
        reservaService.guardar(r);

        return "OK";
    }


    // Cancelar reserva
    @DeleteMapping("/cancelar/{idReserva}")
    public ResponseEntity<String> cancelarReserva(@PathVariable Long idReserva) {

        Optional<Reserva> opt = reservaService.buscarPorId(idReserva);

        if (opt.isEmpty()) {
            return ResponseEntity.ok("NO_EXISTE");
        }

        try {
            reservaService.eliminar(idReserva);
            return ResponseEntity.ok("OK");

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("ERROR_DB");
        }
    }


    // Listar reservas del usuario
    @GetMapping("/mis-reservas")
    public List<ReservaDTO> misReservas(Authentication auth) {
        String correo = auth.getName();
        Usuarios usuario = usuarioService.buscarPorCorreo(correo).orElse(null);

        if (usuario == null) {
            return List.of();
        }

        return reservaService.buscarPorUsuario(usuario)
                .stream()
                .map(ReservaDTO::new)
                .toList();
    }

    @GetMapping("/{idReserva}")
    public ReservaDTO obtenerReserva(@PathVariable Long idReserva) {
        Reserva r = reservaService.buscarPorId(idReserva).orElse(null);
        if (r == null) {
            return null;
        }
        return new ReservaDTO(r);
    }

}
