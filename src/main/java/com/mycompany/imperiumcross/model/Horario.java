package com.mycompany.imperiumcross.model;

import jakarta.persistence.*;
import java.time.LocalTime;

@Entity
@Table(name = "horarios")
public class Horario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idHorario")
    private Integer idHorario;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "idEmpleado", nullable = false)
    private Usuarios empleado;

    @Column(nullable = false, length = 10)
    private String diaSemana;

    @Column(nullable = false)
    private LocalTime horaIngreso;

    @Column(nullable = false)
    private LocalTime horaSalida;

    @Column(nullable = false)
    private Boolean estado = true;


    public Horario() {}

    public Horario(Usuarios empleado, String diaSemana, LocalTime horaIngreso, LocalTime horaSalida, Boolean estado) {
        this.empleado = empleado;
        this.diaSemana = diaSemana;
        this.horaIngreso = horaIngreso;
        this.horaSalida = horaSalida;
        this.estado = estado;
    }

    // Getters y Setters
    public Integer getIdHorario() {
        return idHorario;
    }

    public void setIdHorario(Integer idHorario) {
        this.idHorario = idHorario;
    }

    public Usuarios getEmpleado() {
        return empleado;
    }

    public void setEmpleado(Usuarios empleado) {
        this.empleado = empleado;
    }

    public String getDiaSemana() {
        return diaSemana;
    }

    public void setDiaSemana(String diaSemana) {
        this.diaSemana = diaSemana;
    }

    public LocalTime getHoraIngreso() {
        return horaIngreso;
    }

    public void setHoraIngreso(LocalTime horaIngreso) {
        this.horaIngreso = horaIngreso;
    }

    public LocalTime getHoraSalida() {
        return horaSalida;
    }

    public void setHoraSalida(LocalTime horaSalida) {
        this.horaSalida = horaSalida;
    }

    public Boolean getEstado() {
        return estado;
    }

    public void setEstado(Boolean estado) {
        this.estado = estado;
    }
}
