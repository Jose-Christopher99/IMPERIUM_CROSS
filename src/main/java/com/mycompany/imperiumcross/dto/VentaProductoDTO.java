package com.mycompany.imperiumcross.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class VentaProductoDTO {
    //DATOS DEL CLIENTE
    private String tipoDoc;
    private String documento;
    private String nombre;
    private String apellidoP;
    private String apellidoM;
    private String telefono;
    //DATOS DE LA ORDEN DE VENTAS
    private Integer idMetodoPago;
    private Integer idMetodoEntrega;
    private String notaInterna;
    private BigDecimal montoTotal = BigDecimal.ZERO;

    public BigDecimal getMontoTotal() {
        return montoTotal;
    }

    public void setMontoTotal(BigDecimal montoTotal) {
        this.montoTotal = montoTotal;
    }
    private List<ItemVentaDTO> item= new ArrayList();

    public String getTipoDoc() {
        return tipoDoc;
    }

    public void setTipoDoc(String tipoDoc) {
        this.tipoDoc = tipoDoc;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidoP() {
        return apellidoP;
    }

    public void setApellidoP(String apellidoP) {
        this.apellidoP = apellidoP;
    }

    public String getApellidoM() {
        return apellidoM;
    }

    public void setApellidoM(String apellidoM) {
        this.apellidoM = apellidoM;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public Integer getIdMetodoPago() {
        return idMetodoPago;
    }

    public void setIdMetodoPago(Integer idMetodoPago) {
        this.idMetodoPago = idMetodoPago;
    }

    public Integer getIdMetodoEntrega() {
        return idMetodoEntrega;
    }

    public void setIdMetodoEntrega(Integer idMetodoEntrega) {
        this.idMetodoEntrega = idMetodoEntrega;
    }

    public String getNotaInterna() {
        return notaInterna;
    }

    public void setNotaInterna(String notaInterna) {
        this.notaInterna = notaInterna;
    }

    public List<ItemVentaDTO> getItem() {
        return item;
    }

    public void setItem(List<ItemVentaDTO> item) {
        this.item = item;
    }
}
