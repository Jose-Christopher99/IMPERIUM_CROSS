package com.mycompany.imperiumcross.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public class ClaseProgramadaDTO {

    public Long id;
    public String nombre;
    public LocalDate fecha;
    public LocalTime horaInicio;
    public LocalTime horaFin;
    public Integer capacidad;
    public Boolean estado;
    public String tipo;

    public String coachNombre;
    public String coachApellido;

    public Integer reservasActuales;
}
