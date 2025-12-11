package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.model.MembresiaActivada;
import com.mycompany.imperiumcross.model.OrdenVenta;
import com.mycompany.imperiumcross.repository.MembresiaActivadaRepository;
import com.mycompany.imperiumcross.repository.OrdenVentaRepository;
import com.mycompany.imperiumcross.repository.UsuarioRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final UsuarioRepository usuarioRepo;
    private final MembresiaActivadaRepository membresiaRepo;
    private final OrdenVentaRepository ordenRepo;

    public DashboardService(
            UsuarioRepository usuarioRepo,
            MembresiaActivadaRepository membresiaRepo,
            OrdenVentaRepository ordenRepo
    ) {
        this.usuarioRepo = usuarioRepo;
        this.membresiaRepo = membresiaRepo;
        this.ordenRepo = ordenRepo;
    }

    public Map<String, Object> obtenerDashboardFiltrado(Integer mes, Integer anio, String categoria) {

        List<OrdenVenta> ordenes = ordenRepo.findAll();

        if (anio != null) {
            ordenes = ordenes.stream()
                    .filter(o -> o.getFechaVenta() != null
                    && o.getFechaVenta().getYear() == anio)
                    .toList();
        }

        if (mes != null) {
            ordenes = ordenes.stream()
                    .filter(o -> o.getFechaVenta() != null
                    && o.getFechaVenta().getMonthValue() == mes)
                    .toList();
        }

        if (categoria != null && !categoria.isEmpty()) {
            try {
                Integer categoriaId = Integer.parseInt(categoria);

                ordenes = ordenes.stream()
                        .filter(o -> o.getDetalles() != null
                        && o.getDetalles().stream().anyMatch(
                                d -> d.getProducto() != null
                                && d.getProducto().getCategoria() != null
                                && d.getProducto().getCategoria().getIdCategoria().equals(categoriaId)
                        )
                        )
                        .collect(Collectors.toList());

            } catch (NumberFormatException e) {
                System.out.println("Categoría inválida: " + categoria);
            }
        }

        double ingresosMes = ordenes.stream()
                .mapToDouble(o -> o.getMontoTotal().doubleValue())
                .sum();

        long totalUsuarios = usuarioRepo.count();
        long activas = membresiaRepo.findAll().stream().filter(MembresiaActivada::isEstado).count();
        long pausadas = membresiaRepo.findAll().stream().filter(m -> m.getFechaPausa() != null).count();
        long vencidas = membresiaRepo.findAll().stream().filter(m -> !m.isEstado()).count();

        List<String> meses = new ArrayList<>();
        List<Double> ingresos = new ArrayList<>();

        for (int i = 5; i >= 0; i--) {
            YearMonth ym = YearMonth.now().minusMonths(i);
            meses.add(ym.getMonth().toString().substring(0, 3));

            double total = ordenes.stream()
                    .filter(o -> o.getFechaVenta() != null
                    && YearMonth.from(o.getFechaVenta()).equals(ym))
                    .mapToDouble(o -> o.getMontoTotal().doubleValue())
                    .sum();

            ingresos.add(total);
        }

        Map<String, Object> map = new HashMap<>();
        map.put("totalUsuarios", totalUsuarios);
        map.put("activas", activas);
        map.put("pausadas", pausadas);
        map.put("vencidas", vencidas);
        map.put("reservasHoy", 21);
        map.put("ingresosMes", ingresosMes);
        map.put("chartMeses", meses);
        map.put("chartIngresos", ingresos);

        return map;
    }
}
