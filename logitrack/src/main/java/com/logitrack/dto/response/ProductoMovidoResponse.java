package com.logitrack.dto.response;

public record ProductoMovidoResponse(
        Long productoId,
        String sku,
        String producto,
        Long totalMovido
) {
}
