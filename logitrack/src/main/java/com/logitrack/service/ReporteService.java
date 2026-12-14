package com.logitrack.service;

import com.logitrack.dto.response.InventarioResponse;
import com.logitrack.dto.response.MovimientoResponse;
import com.logitrack.dto.response.ProductoMovidoResponse;
import com.logitrack.dto.response.ResumenResponse;
import com.logitrack.dto.response.StockBodegaResponse;
import com.logitrack.exception.BusinessException;
import com.logitrack.model.Bodega;
import com.logitrack.model.Movimiento;
import com.logitrack.model.Usuario;
import com.logitrack.model.enums.Rol;
import com.logitrack.repository.BodegaRepository;
import com.logitrack.repository.DetalleMovimientoRepository;
import com.logitrack.repository.InventarioBodegaRepository;
import com.logitrack.repository.MovimientoRepository;
import com.logitrack.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private final InventarioBodegaRepository inventarioRepository;
    private final BodegaRepository bodegaRepository;
    private final ProductoRepository productoRepository;
    private final MovimientoRepository movimientoRepository;
    private final DetalleMovimientoRepository detalleRepository;
    private final UsuarioActualService usuarioActualService;

    @Transactional(readOnly = true)
    public List<InventarioResponse> stockBajo(Integer umbral) {
        if (umbral == null || umbral <= 0) {
            throw new BusinessException("El umbral debe ser mayor a 0");
        }
        Usuario actual = usuarioActualService.obtener();
        if (actual.getRol() == Rol.ADMIN) {
            return inventarioRepository.findByCantidadLessThanOrderByCantidadAsc(umbral).stream()
                    .map(InventarioResponse::from)
                    .toList();
        }
        if (actual.getBodega() == null) {
            return List.of();
        }
        return inventarioRepository
                .findByBodegaIdAndCantidadLessThanOrderByCantidadAsc(actual.getBodega().getId(), umbral).stream()
                .map(InventarioResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MovimientoResponse> movimientosEntre(LocalDate inicio, LocalDate fin) {
        if (inicio.isAfter(fin)) {
            throw new BusinessException("La fecha de inicio no puede ser posterior a la fecha fin");
        }
        LocalDateTime desde = inicio.atStartOfDay();
        LocalDateTime hasta = fin.plusDays(1).atStartOfDay().minusSeconds(1);
        List<Movimiento> movimientos = movimientoRepository.findByFechaEntre(desde, hasta);

        Usuario actual = usuarioActualService.obtener();
        if (actual.getRol() != Rol.ADMIN) {
            Bodega bodega = actual.getBodega();
            movimientos = movimientos.stream()
                    .filter(m -> involucraBodega(m, bodega))
                    .toList();
        }
        return movimientos.stream().map(MovimientoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ResumenResponse resumen() {
        usuarioActualService.validarAdmin();

        List<StockBodegaResponse> stockPorBodega = bodegaRepository.stockPorBodega().stream()
                .map(fila -> {
                    int capacidad = ((Number) fila[3]).intValue();
                    long total = ((Number) fila[4]).longValue();
                    double porcentaje = capacidad > 0 ? Math.round(total * 10000.0 / capacidad) / 100.0 : 0;
                    return new StockBodegaResponse(
                            ((Number) fila[0]).longValue(),
                            (String) fila[1],
                            (String) fila[2],
                            capacidad,
                            total,
                            porcentaje
                    );
                })
                .toList();

        List<ProductoMovidoResponse> masMovidos = detalleRepository.productosMasMovidos(PageRequest.of(0, 5)).stream()
                .map(fila -> new ProductoMovidoResponse(
                        ((Number) fila[0]).longValue(),
                        (String) fila[1],
                        (String) fila[2],
                        ((Number) fila[3]).longValue()
                ))
                .toList();

        long totalUnidades = stockPorBodega.stream().mapToLong(StockBodegaResponse::totalUnidades).sum();

        return new ResumenResponse(
                bodegaRepository.count(),
                productoRepository.count(),
                movimientoRepository.count(),
                totalUnidades,
                stockPorBodega,
                masMovidos,
                LocalDateTime.now()
        );
    }

    private boolean involucraBodega(Movimiento movimiento, Bodega bodega) {
        if (bodega == null) return false;
        Long id = bodega.getId();
        return (movimiento.getBodegaOrigen() != null && movimiento.getBodegaOrigen().getId().equals(id))
                || (movimiento.getBodegaDestino() != null && movimiento.getBodegaDestino().getId().equals(id));
    }
}