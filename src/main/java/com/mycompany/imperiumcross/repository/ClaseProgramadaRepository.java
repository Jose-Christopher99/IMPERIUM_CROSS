package com.mycompany.imperiumcross.repository;

import com.mycompany.imperiumcross.model.ClaseProgramada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ClaseProgramadaRepository extends JpaRepository<ClaseProgramada, Long> {

    List<ClaseProgramada> findByFecha(LocalDate fecha);

    List<ClaseProgramada> findByFechaAndEstado(LocalDate fecha, Boolean estado);

    List<ClaseProgramada> findByTipo(ClaseProgramada.TipoClase tipo);

    List<ClaseProgramada> findByEstadoTrue();

    @Query("SELECT c FROM ClaseProgramada c WHERE c.fecha BETWEEN :inicio AND :fin AND c.estado = true")
    List<ClaseProgramada> findClasesSemana(@Param("inicio") LocalDate inicio,
                                           @Param("fin") LocalDate fin);
}
