package com.logitrack.dto.response;

import com.logitrack.model.Producto;

import java.math.BigDecimal;

public record ProductoResponse(
        Long id,
        String sku,
        String nombre,
        BigDecimal precio,
        Long categoriaId,
        String categoria,
        Integer stockTotal
) {
    public static ProductoResponse from(Producto p, Integer stockTotal) {
        return new ProductoResponse(
                p.getId(),
                p.getSku(),
                p.getNombre(),
                p.getPrecio(),
                p.getCategoria().getId(),
                p.getCategoria().getNombre(),
                stockTotal
        );
    }
}