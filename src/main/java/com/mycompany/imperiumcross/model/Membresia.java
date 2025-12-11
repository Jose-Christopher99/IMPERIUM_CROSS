package com.mycompany.imperiumcross.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "membresia")
public class Membresia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idMembresia")
    private Integer idMembresia;

    @Column(name = "nombre", nullable = false, length = 25)
    private String nombre;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "precioMembresia", nullable = false, precision = 5, scale = 2)
    private BigDecimal precioMembresia;

    @Column(name = "duracion_dias", nullable = false)
    private Integer duracionDias;

    @ManyToOne
    @JoinColumn(name = "idPromocion")
    private Promocion promocion;

    @Column(name = "estado", nullable = false)
    private Boolean estado = true;
    

    // GETTERS & SETTERS
    public Integer getIdMembresia() {
        return idMembresia;
    }

    public void setIdMembresia(Integer idMembresia) {
        this.idMembresia = idMembresia;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getPrecioMembresia() {
        return precioMembresia;
    }

    public void setPrecioMembresia(BigDecimal precioMembresia) {
        this.precioMembresia = precioMembresia;
    }

    public Integer getDuracionDias() {
        return duracionDias;
    }

    public void setDuracionDias(Integer duracionDias) {
        this.duracionDias = duracionDias;
    }

    public Promocion getPromocion() {
        return promocion;
    }

    public void setPromocion(Promocion promocion) {
        this.promocion = promocion;
    }

    public Boolean getEstado() {
        return estado;
    }

    public void setEstado(Boolean estado) {
        this.estado = estado;
    }
}
