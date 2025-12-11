package com.mycompany.imperiumcross.controller;

import com.mycompany.imperiumcross.dto.VentaProductoDTO;
import com.mycompany.imperiumcross.model.OrdenVenta;
import com.mycompany.imperiumcross.service.VentaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/venta")
public class VentaApiController {
    private final VentaService ventaService;

    public VentaApiController(VentaService ventaService) {
        this.ventaService = ventaService;
    }

    @PostMapping("/finalizar")
    public ResponseEntity<Map<String, Object>> registrarVentaApi(@RequestBody VentaProductoDTO ventaDTO) {     
        if (ventaDTO.getItem().isEmpty()) {
            Map<String, Object> error = new HashMap<>();
            error.put("status", "error");
            error.put("message", "El carrito de ventas no puede estar vacío.");
            return ResponseEntity.badRequest().body(error);
        }

        try {
            Integer idEmpleado = 31; // Aquí sí dejamos el hardcode si es para API externa o pruebas
            OrdenVenta ordenGuardada = ventaService.registrarVentaProducto(ventaDTO, idEmpleado);
            
            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("idOrden", ordenGuardada.getIdOrden()); // Verifica el getter exacto en tu modelo
            response.put("montoTotal", ventaDTO.getMontoTotal().toString());
            response.put("message", "Venta registrada y stocks actualizados.");
            
            return ResponseEntity.ok(response);
            
        } catch(Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("message", e.getMessage()); 
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
}