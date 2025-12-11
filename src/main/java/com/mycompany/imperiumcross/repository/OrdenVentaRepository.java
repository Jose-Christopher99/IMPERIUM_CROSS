package com.mycompany.imperiumcross.repository;

import com.mycompany.imperiumcross.model.OrdenVenta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrdenVentaRepository extends JpaRepository<OrdenVenta, Integer> {
     List<OrdenVenta> findTop10ByOrderByFechaVentaDesc();
}
