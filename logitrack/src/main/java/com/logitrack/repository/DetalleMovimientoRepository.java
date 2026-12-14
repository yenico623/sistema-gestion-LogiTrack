package com.logitrack.repository;

import com.logitrack.model.DetalleMovimiento;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface DetalleMovimientoRepository extends JpaRepository<DetalleMovimiento, Long> {

    @Query("SELECT p.id, p.sku, p.nombre, SUM(d.cantidad) " +
            "FROM DetalleMovimiento d JOIN d.producto p " +
            "GROUP BY p.id, p.sku, p.nombre ORDER BY SUM(d.cantidad) DESC")
    List<Object[]> productosMasMovidos(Pageable pageable);
}