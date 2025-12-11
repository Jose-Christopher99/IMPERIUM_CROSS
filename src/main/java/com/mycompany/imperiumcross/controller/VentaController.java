package com.mycompany.imperiumcross.controller;

import com.mycompany.imperiumcross.dto.CheckoutItemDTO;
import com.mycompany.imperiumcross.dto.CheckoutRequestDTO;
import com.mycompany.imperiumcross.model.*;
import com.mycompany.imperiumcross.repository.MetodoEntregaRepository;
import com.mycompany.imperiumcross.repository.MetodoPagoRepository;
import com.mycompany.imperiumcross.service.OrdenVentaService;
import com.mycompany.imperiumcross.service.ProductoService;
import com.mycompany.imperiumcross.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/api/ventas")
public class VentaController {

    @Autowired
    private OrdenVentaService ordenVentaService;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private MetodoPagoRepository metodoPagoRepository;

    @Autowired
    private MetodoEntregaRepository metodoEntregaRepository;

    @PostMapping("/crear")
    @ResponseBody
    public ResponseEntity<?> crearVenta(@RequestBody CheckoutRequestDTO dto,
                                        Authentication auth) {
        try {

            if (dto.getItems() == null || dto.getItems().isEmpty()) {
                return ResponseEntity.badRequest().body("El carrito está vacío");
            }

            if (dto.getTotal() == null || dto.getTotal().compareTo(BigDecimal.ZERO) <= 0) {
                return ResponseEntity.badRequest().body("El total de la venta es inválido");
            }

            if (auth == null) {
                return ResponseEntity.status(401).body("Usuario no autenticado");
            }

            String correo = auth.getName();
            Usuarios usuario = usuarioService.buscarPorCorreo(correo)
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado: " + correo));

            if (usuario.getPersona() == null) {
                return ResponseEntity.badRequest().body("El usuario no tiene un cliente asociado");
            }

            Persona cliente = usuario.getPersona();

            String nombreMetodoPago;
            switch (dto.getMetodoPago()) {
                case "yape": nombreMetodoPago = "Yape"; break;
                case "plin": nombreMetodoPago = "Plin"; break;
                case "efectivo": nombreMetodoPago = "Efectivo"; break;
                case "tarjeta":
                default: nombreMetodoPago = "Tarjeta"; break;
            }

            MetodoPago metodoPago = metodoPagoRepository
                    .findByNombreMetodoIgnoreCase(nombreMetodoPago)
                    .orElseThrow(() -> new RuntimeException("Método de pago no encontrado"));

            String nombreEntrega = dto.getMetodoEntrega().equals("delivery")
                    ? "Delivery"
                    : "Recojo en tienda";

            MetodoEntrega metodoEntrega = metodoEntregaRepository
                    .findByTipoEntregaIgnoreCase(nombreEntrega)
                    .orElse(null);

            OrdenVenta orden = new OrdenVenta();
            orden.setCliente(cliente);
            orden.setEmpleado(null);
            orden.setFechaVenta(LocalDate.now());
            orden.setHoraVenta(LocalTime.now());
            orden.setMontoTotal(dto.getTotal());
            orden.setMetodoPago(metodoPago);
            orden.setMetodoEntrega(metodoEntrega);
            orden.setEstado(true);
            orden.setEstadoDetalle("recibido");

            List<DetalleVenta> detalles = new ArrayList<>();

            for (CheckoutItemDTO itemDTO : dto.getItems()) {

                Producto producto = productoService.buscarPorId(itemDTO.getIdProducto())
                        .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + itemDTO.getIdProducto()));

                if (producto.getStock() != null) {
                    int nuevoStock = producto.getStock() - itemDTO.getCantidad();
                    if (nuevoStock < 0) {
                        throw new RuntimeException("Stock insuficiente para: " + producto.getNombre());
                    }
                    producto.setStock(nuevoStock);
                    productoService.guardar(producto);
                }

                DetalleVenta detalle = new DetalleVenta();
                detalle.setOrden(orden);
                detalle.setProducto(producto);
                detalle.setCantidad(itemDTO.getCantidad());
                detalle.setPrecioUnitario(itemDTO.getPrecioUnitario());
                detalle.setPrecioOriginal(itemDTO.getPrecioOriginal());
                detalle.setDescuento(itemDTO.getDescuento());

                detalle.setEstadoDetalle("REGISTRADO");
                detalle.setEstado(true);

                detalles.add(detalle);
            }

            orden.setDetalles(detalles);

            OrdenVenta guardada = ordenVentaService.guardar(orden);

            return ResponseEntity.ok("OK:" + guardada.getIdOrden());

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("ERROR: " + e.getMessage());
        }
    }
}
