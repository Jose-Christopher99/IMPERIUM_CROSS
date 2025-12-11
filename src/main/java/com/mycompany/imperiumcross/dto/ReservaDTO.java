package com.mycompany.imperiumcross.dto;

import com.mycompany.imperiumcross.model.*;

public class ReservaDTO {

    public Long id;
    public String nombreClase;
    public String tipo;
    public String fecha;
    public String horaInicio;
    public String horaFin;
    public Integer capacidad;

    public String coachNombre;
    public String coachApellido;

    public ReservaDTO(Reserva r) {
        this.id = r.getId();

        ClaseProgramada c = r.getClase();

        this.nombreClase = c.getNombre();
        this.tipo = (c.getTipo() != null ? c.getTipo().name() : "");
        this.fecha = c.getFecha().toString();
        this.horaInicio = c.getHoraInicio().toString();
        this.horaFin = c.getHoraFin().toString();
        this.capacidad = c.getCapacidad();

        if (c.getCoach() != null && c.getCoach().getPersona() != null) {
            this.coachNombre = c.getCoach().getPersona().getNombre();
            this.coachApellido = c.getCoach().getPersona().getApellidoP();
        }
    }
}
