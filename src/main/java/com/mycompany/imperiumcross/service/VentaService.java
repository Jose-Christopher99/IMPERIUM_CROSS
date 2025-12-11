package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.dto.VentaProductoDTO;
import com.mycompany.imperiumcross.model.MetodoEntrega;
import com.mycompany.imperiumcross.model.MetodoPago;
import com.mycompany.imperiumcross.model.OrdenVenta;
import java.util.List;

public interface VentaService {
    OrdenVenta registrarVentaProducto(VentaProductoDTO ventaDTO, Integer idEmpleado)throws Exception;
    List<MetodoPago> listarMetodosPago();
    List<MetodoEntrega> listarMetodosEntrega();
}
