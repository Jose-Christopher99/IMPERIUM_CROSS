package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.dto.VentaMembresiaDTO;
import com.mycompany.imperiumcross.model.OrdenVenta;

public interface VentaMembresiaService {
    OrdenVenta registrarVentaCliente(VentaMembresiaDTO ventaDTO, Integer idEmpleado)throws Exception;
}
