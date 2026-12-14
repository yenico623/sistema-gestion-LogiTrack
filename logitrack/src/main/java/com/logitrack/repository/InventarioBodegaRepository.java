package com.logitrack.repository;

import com.logitrack.model.InventarioBodega;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InventarioBodegaRepository extends JpaRepository<InventarioBodega, Long> {

    Optional<InventarioBodega> findByBodegaIdAndProductoId(Long bodegaId, Long productoId);

    List<InventarioBodega> findByBodegaId(Long bodegaId);

    List<InventarioBodega> findByProductoId(Long productoId);

    boolean existsByBodegaId(Long bodegaId);

    boolean existsByProductoId(Long productoId);

    List<InventarioBodega> findByCantidadLessThanOrderByCantidadAsc(Integer umbral);

    List<InventarioBodega> findByBodegaIdAndCantidadLessThanOrderByCantidadAsc(Long bodegaId, Integer umbral);

    @Query("SELECT COALESCE(SUM(i.cantidad), 0) FROM InventarioBodega i WHERE i.producto.id = :productoId")
    Long sumarStockPorProducto(@Param("productoId") Long productoId);

    @Query("SELECT COALESCE(SUM(i.cantidad), 0) FROM InventarioBodega i WHERE i.bodega.id = :bodegaId")
    Long sumarCantidadPorBodega(@Param("bodegaId") Long bodegaId);
}