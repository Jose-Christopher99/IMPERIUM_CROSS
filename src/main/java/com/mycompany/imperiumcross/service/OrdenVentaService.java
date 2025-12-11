package com.mycompany.imperiumcross.service;

import java.util.List;
import java.util.Optional;
import com.mycompany.imperiumcross.model.OrdenVenta;
import org.springframework.data.domain.Page;

public interface OrdenVentaService {

    OrdenVenta guardar(OrdenVenta orden);

    List<OrdenVenta> listarTodos();

    Optional<OrdenVenta> buscarPorId(Integer idOrden);

    Page<OrdenVenta> paginar(int page, int size);

}
