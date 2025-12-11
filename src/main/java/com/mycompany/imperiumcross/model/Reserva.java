package com.mycompany.imperiumcross.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservas")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fecha_reserva")
    private LocalDateTime fechaReserva;

    @ManyToOne
    @JoinColumn(name = "clase_id")
    private ClaseProgramada clase;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuarios usuario;

    public Reserva() {
    }

    public Reserva(LocalDateTime fechaReserva, ClaseProgramada clase, Usuarios usuario) {
        this.fechaReserva = fechaReserva;
        this.clase = clase;
        this.usuario = usuario;
    }

    // GETTERS & SETTERS
    public Long getId() {
        return id;
    }

    public LocalDateTime getFechaReserva() {
        return fechaReserva;
    }

    public ClaseProgramada getClase() {
        return clase;
    }

    public Usuarios getUsuario() {
        return usuario;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setFechaReserva(LocalDateTime fechaReserva) {
        this.fechaReserva = fechaReserva;
    }

    public void setClase(ClaseProgramada clase) {
        this.clase = clase;
    }

    public void setUsuario(Usuarios usuario) {
        this.usuario = usuario;
    }
}
