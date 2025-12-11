package com.mycompany.imperiumcross.repository;

import com.mycompany.imperiumcross.model.MembresiaActivada;
import com.mycompany.imperiumcross.model.Persona;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MembresiaActivadaRepository extends JpaRepository<MembresiaActivada, Integer> {

    List<MembresiaActivada> findByCliente(Persona cliente);


    // HISTORIAL MEMBRESIA
    @Query("SELECT m FROM MembresiaActivada m " +
           "JOIN FETCH m.membresia " +
           "JOIN FETCH m.horarioMembresia " +
           "JOIN FETCH m.ordenVenta ov " +
           "JOIN FETCH ov.metodoPago " +
           "WHERE m.cliente = :cliente " +
           "ORDER BY m.fechaFin DESC")
    List<MembresiaActivada> obtenerMembresiasOrdenadas(Persona cliente);


    // OBTENER SI LA MEMBRESIA ESTÁ ACTIVADA
    @Query("SELECT m FROM MembresiaActivada m " +
           "WHERE m.cliente = :cliente " +
           "AND m.estado = true " +
           "AND (m.fechaFin IS NULL OR m.fechaFin >= CURRENT_DATE) " +
           "ORDER BY m.fechaInicio DESC")
    MembresiaActivada obtenerActiva(Persona cliente);

    List<MembresiaActivada> findByClienteOrderByFechaInicioDesc(Persona cliente);
}
