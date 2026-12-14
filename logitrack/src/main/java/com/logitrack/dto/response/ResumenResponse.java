package com.logitrack.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record ResumenResponse(
        long totalBodegas,
        long totalProductos,
        long totalMovimientos,
        long totalUnidades,
        List<StockBodegaResponse> stockPorBodega,
        List<ProductoMovidoResponse> productosMasMovidos,
        LocalDateTime generado
) {
}
