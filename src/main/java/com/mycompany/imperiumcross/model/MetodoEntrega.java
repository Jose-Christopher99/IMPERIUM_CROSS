package com.mycompany.imperiumcross.model;

import jakarta.persistence.*;

@Entity
@Table(name = "metodo_entrega")
public class MetodoEntrega {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idEntrega")
    private Integer idEntrega;

    @Column(name = "tipoEntrega", nullable = false, length = 20)
    private String tipoEntrega;

    @Column(name = "tipo_entrega", insertable = false, updatable = false)
    private String tipoEntregaDuplicado;

    // GETTERS & SETTERS
    public Integer getIdEntrega() {
        return idEntrega;
    }

    public void setIdEntrega(Integer idEntrega) {
        this.idEntrega = idEntrega;
    }

    public String getTipoEntrega() {
        if (tipoEntrega == null || tipoEntrega.isEmpty()) {
            return tipoEntregaDuplicado;
        }
        return tipoEntrega;
    }

    public void setTipoEntrega(String tipoEntrega) {
        this.tipoEntrega = tipoEntrega;
    }
}
