package com.logitrack.repository;

import com.logitrack.model.Bodega;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BodegaRepository extends JpaRepository<Bodega, Long> {

    List<Bodega> findByCiudadId(Long ciudadId);

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);

    boolean existsByCiudadId(Long ciudadId);

    @Query("SELECT b.id, b.nombre, c.nombre, b.capacidad, COALESCE(SUM(i.cantidad), 0) " +
            "FROM Bodega b JOIN b.ciudad c LEFT JOIN InventarioBodega i ON i.bodega.id = b.id " +
            "GROUP BY b.id, b.nombre, c.nombre, b.capacidad ORDER BY b.id")
    List<Object[]> stockPorBodega();
}