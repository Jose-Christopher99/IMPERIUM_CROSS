package com.mycompany.imperiumcross.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "membresias_activadas")
public class MembresiaActivada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idActivacion")
    private Integer idActivacion;

    @ManyToOne
    @JoinColumn(name = "idOrden_Venta", nullable = false)
    private OrdenVenta ordenVenta;

    @ManyToOne
    @JoinColumn(name = "idHorario", nullable = false)
    private HorarioMembresia horarioMembresia;

    @ManyToOne
    @JoinColumn(name = "idEmpleado")
    private Persona empleado;

    @ManyToOne
    @JoinColumn(name = "idCliente", nullable = false)
    private Persona cliente;

    @ManyToOne
    @JoinColumn(name = "idMembresia", nullable = false)
    private Membresia membresia;

    @Column(name = "fechaInicio")
    private LocalDate fechaInicio;

    @Column(name = "fechaFin")
    private LocalDate fechaFin;

    @Column(name = "estado", nullable = false)
    private Boolean estado = true;

    // Getters & Setters
    public Integer getIdActivacion() {
        return idActivacion;
    }

    public void setIdActivacion(Integer idActivacion) {
        this.idActivacion = idActivacion;
    }

    public OrdenVenta getOrdenVenta() {
        return ordenVenta;
    }

    public void setOrdenVenta(OrdenVenta ordenVenta) {
        this.ordenVenta = ordenVenta;
    }

    public HorarioMembresia getHorarioMembresia() {
        return horarioMembresia;
    }

    public void setHorarioMembresia(HorarioMembresia horarioMembresia) {
        this.horarioMembresia = horarioMembresia;
    }

    public Persona getEmpleado() {
        return empleado;
    }

    public void setEmpleado(Persona empleado) {
        this.empleado = empleado;
    }

    public Persona getCliente() {
        return cliente;
    }

    public void setCliente(Persona cliente) {
        this.cliente = cliente;
    }

    public Membresia getMembresia() {
        return membresia;
    }

    public void setMembresia(Membresia membresia) {
        this.membresia = membresia;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public boolean isEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    @Column(name = "dias_congelados")
    private Integer diasCongelados = 0;

    public Integer getDiasCongelados() {
        return diasCongelados;
    }

    public void setDiasCongelados(Integer diasCongelados) {
        this.diasCongelados = diasCongelados;
    }

    @Column(name = "fechaPausa")
    private LocalDate fechaPausa;

    public LocalDate getFechaPausa() {
        return fechaPausa;
    }

    public void setFechaPausa(LocalDate fechaPausa) {
        this.fechaPausa = fechaPausa;
    }

}
