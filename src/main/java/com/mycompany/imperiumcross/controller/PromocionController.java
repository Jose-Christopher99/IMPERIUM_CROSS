package com.mycompany.imperiumcross.controller;

import com.mycompany.imperiumcross.model.Promocion;
import com.mycompany.imperiumcross.service.PromocionService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Controller
@RequestMapping("/admin/promociones")
public class PromocionController {

    private final PromocionService promocionService;

    public PromocionController(PromocionService promocionService) {
        this.promocionService = promocionService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("promociones", promocionService.listarTodos());
        return "admin/promociones";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("promocion", new Promocion());
        return "admin/formPromociones";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model) {
        Optional<Promocion> op = promocionService.buscarPorId(id);
        if (op.isEmpty()) return "admin/promociones";
        model.addAttribute("promocion", op.get());
        return "admin/formPromociones";
    }

    @PostMapping("/guardar")
    @ResponseBody
    public String guardar(
            @RequestParam(required = false) Integer idPromocion,
            @RequestParam String nombre,
            @RequestParam BigDecimal porcentajeDescto,

            @RequestParam("fechaInicio")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaInicio,

            @RequestParam("fechaFin")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaFin,

            @RequestParam Boolean estado
    ) {

        Promocion promo;

        if (idPromocion != null) {
            promo = promocionService.buscarPorId(idPromocion).orElse(new Promocion());
        } else {
            promo = new Promocion();
        }

        promo.setNombre(nombre);
        promo.setPorcentajeDescto(porcentajeDescto);
        promo.setFechaInicio(fechaInicio);
        promo.setFechaFin(fechaFin);
        promo.setEstado(estado);

        promocionService.guardar(promo);

        return "OK"; // ← respuesta para AJAX
    }

    @PostMapping("/eliminar/{id}")
    @ResponseBody
    public String eliminar(@PathVariable Integer id) {
        try {
            promocionService.eliminar(id);
            return "OK";
        } catch (Exception e) {
            return "ERROR";
        }
    }
}
