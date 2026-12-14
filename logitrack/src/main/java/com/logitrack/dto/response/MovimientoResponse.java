package com.logitrack.dto.response;

import com.logitrack.model.Movimiento;

import java.time.LocalDateTime;
import java.util.List;

public record MovimientoResponse(
        Long id,
        LocalDateTime fecha,
        String tipo,
        String usuario,
        String usuarioNombre,
        Long bodegaOrigenId,
        String bodegaOrigen,
        Long bodegaDestinoId,
        String bodegaDestino,
        String observacion,
        List<DetalleMovimientoResponse> detalles,
        Integer totalUnidades
) {
    public static MovimientoResponse from(Movimiento m) {
        List<DetalleMovimientoResponse> detalles = m.getDetalles().stream()
                .map(DetalleMovimientoResponse::from)
                .toList();
        int total = m.getDetalles().stream()
                .mapToInt(d -> d.getCantidad())
                .sum();
        return new MovimientoResponse(
                m.getId(),
                m.getFecha(),
                m.getTipo().name(),
                m.getUsuario().getUsername(),
                m.getUsuario().getNombre(),
                m.getBodegaOrigen() != null ? m.getBodegaOrigen().getId() : null,
                m.getBodegaOrigen() != null ? m.getBodegaOrigen().getNombre() : null,
                m.getBodegaDestino() != null ? m.getBodegaDestino().getId() : null,
                m.getBodegaDestino() != null ? m.getBodegaDestino().getNombre() : null,
                m.getObservacion(),
                detalles,
                total
        );
    }
}