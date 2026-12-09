package com.logitrack.repository;

import com.logitrack.model.InventarioBodega;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InventarioBodegaRepository extends JpaRepository<InventarioBodega, Long> {

    Optional<InventarioBodega> findByBodegaIdAndProductoId(Long bodegaId, Long productoId);

    List<InventarioBodega> findByBodegaId(Long bodegaId);

    List<InventarioBodega> findByProductoId(Long productoId);
}