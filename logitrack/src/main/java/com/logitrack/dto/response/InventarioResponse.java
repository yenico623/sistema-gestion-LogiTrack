package com.logitrack.dto.response;
import com.logitrack.model.InventarioBodega;

public record InventarioResponse(
        Long id,
        Long bodegaId,
        String bodega,
        Long productoId,
        String sku,
        String producto,
        Integer cantidad
) {
    public static InventarioResponse from(InventarioBodega i) {
        return new InventarioResponse(
                i.getId(),
                i.getBodega().getId(),
                i.getBodega().getNombre(),
                i.getProducto().getId(),
                i.getProducto().getSku(),
                i.getProducto().getNombre(),
                i.getCantidad()
        );
    }
}