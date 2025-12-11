package com.mycompany.imperiumcross.controller;

import com.mycompany.imperiumcross.model.OrdenVenta;
import com.mycompany.imperiumcross.service.OrdenVentaService;
import com.mycompany.imperiumcross.service.PdfService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Page;

@Controller
@RequestMapping("/admin/pedidos")
public class AdminPedidoController {

    private final OrdenVentaService ordenVentaService;
    private final PdfService pdfService;

    public AdminPedidoController(OrdenVentaService ordenVentaService, PdfService pdfService) {
        this.ordenVentaService = ordenVentaService;
        this.pdfService = pdfService;
    }

    // LISTA DE PEDIDOS (PAGINADA, SIEMPRE COMO FRAGMENTO)
    @GetMapping
    public String listarPedidos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Page<OrdenVenta> pedidos = ordenVentaService.paginar(page, size);

        model.addAttribute("pedidos",       pedidos.getContent());
        model.addAttribute("paginaActual",  page);
        model.addAttribute("totalPaginas",  pedidos.getTotalPages());
        return "admin/pedidos :: pedidosFragment";
    }

    // DETALLE PARA EL MODAL
    @GetMapping("/{id}/detalle")
    public String verPedidoDetalle(@PathVariable Integer id, Model model) {

        OrdenVenta orden = ordenVentaService.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));

        model.addAttribute("pedido", orden);

        return "admin/pedido-detalle-fragment :: detallePedido";
    }

    // ACTUALIZAR ESTADO DETALLADO
    @PostMapping("/{id}/estado")
    @ResponseBody
    public ResponseEntity<String> actualizarEstadoDetalle(
            @PathVariable Integer id,
            @RequestParam("estado") String estado) {

        OrdenVenta orden = ordenVentaService.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));

        orden.setEstadoDetalle(estado);
        ordenVentaService.guardar(orden);

        return ResponseEntity.ok("OK");
    }

    // GUARDAR NOTA INTERNA
    @PostMapping("/{id}/nota")
    @ResponseBody
    public ResponseEntity<String> guardarNota(
            @PathVariable Integer id,
            @RequestParam("nota") String nota) {

        OrdenVenta orden = ordenVentaService.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado"));

        orden.setNotaInterna(nota);
        ordenVentaService.guardar(orden);

        return ResponseEntity.ok("OK");
    }

    // EXPORTAR PDF
    @GetMapping("/{id}/pdf")
    public void exportarPDF(@PathVariable Integer id, HttpServletResponse response) throws Exception {
        pdfService.generarFacturaPedido(id, response);
    }
}
