package com.logitrack.dto.response;

public record StockBodegaResponse(
        Long bodegaId,
        String bodega,
        String ciudad,
        Integer capacidad,
        Long totalUnidades,
        Double porcentajeOcupacion
) {
}