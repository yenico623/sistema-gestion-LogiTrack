package com.logitrack.dto.response;

import com.logitrack.model.DetalleMovimiento;

public record DetalleMovimientoResponse(
        Long productoId,
        String sku,
        String producto,
        Integer cantidad
) {
    public static DetalleMovimientoResponse from(DetalleMovimiento d) {
        return new DetalleMovimientoResponse(
                d.getProducto().getId(),
                d.getProducto().getSku(),
                d.getProducto().getNombre(),
                d.getCantidad()
        );
    }
}
