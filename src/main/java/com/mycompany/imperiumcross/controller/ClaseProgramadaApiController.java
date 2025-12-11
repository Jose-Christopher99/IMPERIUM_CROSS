package com.mycompany.imperiumcross.controller;

import com.mycompany.imperiumcross.dto.ClaseProgramadaDTO;
import com.mycompany.imperiumcross.model.ClaseProgramada;
import com.mycompany.imperiumcross.model.Persona;
import com.mycompany.imperiumcross.service.ClaseProgramadaService;
import com.mycompany.imperiumcross.service.ReservaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
public class ClaseProgramadaApiController {

    private final ClaseProgramadaService claseService;
    private final ReservaService reservaService;

    public ClaseProgramadaApiController(ClaseProgramadaService claseService,
                                        ReservaService reservaService) {
        this.claseService = claseService;
        this.reservaService = reservaService;
    }

    @GetMapping("/api/clases")
    public List<ClaseProgramadaDTO> listarClases() {

        return claseService.listarActivas()
                .stream()
                .map(c -> {

                    ClaseProgramadaDTO dto = new ClaseProgramadaDTO();
                    dto.id = c.getId();
                    dto.nombre = c.getNombre();
                    dto.fecha = c.getFecha();
                    dto.horaInicio = c.getHoraInicio();
                    dto.horaFin = c.getHoraFin();
                    dto.capacidad = c.getCapacidad();
                    dto.estado = c.getEstado();
                    dto.tipo = c.getTipo() != null ? c.getTipo().name() : null;

                    if (c.getCoach() != null) {
                        Persona p = c.getCoach().getPersona();

                        if (p != null) {
                            dto.coachNombre = p.getNombre();
                            dto.coachApellido = p.getApellidoP() + " " + p.getApellidoM();
                        } else {
                            dto.coachNombre = "Sin asignar";
                            dto.coachApellido = "";
                        }

                    } else {
                        dto.coachNombre = "Sin asignar";
                        dto.coachApellido = "";
                    }

                    dto.reservasActuales = reservaService.listarPorClase(c).size();

                    return dto;
                })
                .collect(Collectors.toList());
    }
}
