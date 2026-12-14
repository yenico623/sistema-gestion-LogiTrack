package com.logitrack.repository;

import com.logitrack.model.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    List<Movimiento> findAllByOrderByFechaDesc();

    @Query("SELECT m FROM Movimiento m WHERE m.bodegaOrigen.id = :bodegaId OR m.bodegaDestino.id = :bodegaId ORDER BY m.fecha DESC")
    List<Movimiento> findByBodega(@Param("bodegaId") Long bodegaId);

    @Query("SELECT m FROM Movimiento m WHERE m.fecha BETWEEN :inicio AND :fin ORDER BY m.fecha DESC")
    List<Movimiento> findByFechaEntre(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);
}