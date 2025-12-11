package com.mycompany.imperiumcross.service;

import jakarta.servlet.http.HttpServletResponse;

public interface PdfService {

    void generarFacturaPedido(Integer idPedido, HttpServletResponse response) throws Exception;
}
