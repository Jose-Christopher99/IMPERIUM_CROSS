package com.mycompany.imperiumcross.repository;

import com.mycompany.imperiumcross.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    List<Producto> findByEstadoTrueAndStockGreaterThan(Integer stock);

    List<Producto> findTop5ByEstadoTrueOrderByIdProductoDesc();

}
