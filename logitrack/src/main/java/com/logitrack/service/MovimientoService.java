package com.logitrack.service;

import com.logitrack.dto.request.DetalleMovimientoRequest;
import com.logitrack.dto.request.MovimientoRequest;
import com.logitrack.dto.response.MovimientoResponse;
import com.logitrack.exception.BusinessException;
import com.logitrack.exception.ForbiddenException;
import com.logitrack.exception.ResourceNotFoundException;
import com.logitrack.model.Bodega;
import com.logitrack.model.DetalleMovimiento;
import com.logitrack.model.InventarioBodega;
import com.logitrack.model.Movimiento;
import com.logitrack.model.Producto;
import com.logitrack.model.Usuario;
import com.logitrack.model.enums.Rol;
import com.logitrack.model.enums.TipoMovimiento;
import com.logitrack.repository.InventarioBodegaRepository;
import com.logitrack.repository.MovimientoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class MovimientoService {

    private final MovimientoRepository movimientoRepository;
    private final InventarioBodegaRepository inventarioRepository;
    private final BodegaService bodegaService;
    private final ProductoService productoService;
    private final UsuarioActualService usuarioActualService;

    @Transactional
    public MovimientoResponse registrar(MovimientoRequest request) {
        Usuario actual = usuarioActualService.obtener();
        validarBodegasSegunTipo(request);
        validarProductosRepetidos(request.detalles());

        Bodega origen = request.bodegaOrigenId() != null
                ? bodegaService.buscarEntidad(request.bodegaOrigenId())
                : null;
        Bodega destino = request.bodegaDestinoId() != null
                ? bodegaService.buscarEntidad(request.bodegaDestinoId())
                : null;

        if (request.tipo() == TipoMovimiento.ENTRADA) {
            bodegaService.validarAcceso(destino.getId());
        } else {
            bodegaService.validarAcceso(origen.getId());
        }

        if (destino != null) {
            validarCapacidad(destino, request.detalles());
        }

        Movimiento movimiento = new Movimiento();
        movimiento.setTipo(request.tipo());
        movimiento.setUsuario(actual);
        movimiento.setBodegaOrigen(origen);
        movimiento.setBodegaDestino(destino);
        movimiento.setObservacion(request.observacion());

        for (DetalleMovimientoRequest detalle : request.detalles()) {
            Producto producto = productoService.buscarEntidad(detalle.productoId());
            if (origen != null) {
                restarStock(origen, producto, detalle.cantidad());
            }
            if (destino != null) {
                sumarStock(destino, producto, detalle.cantidad());
            }
            movimiento.getDetalles().add(new DetalleMovimiento(null, movimiento, producto, detalle.cantidad()));
        }

        return MovimientoResponse.from(movimientoRepository.save(movimiento));
    }

    @Transactional(readOnly = true)
    public List<MovimientoResponse> listar() {
        Usuario actual = usuarioActualService.obtener();
        List<Movimiento> movimientos;
        if (actual.getRol() == Rol.ADMIN) {
            movimientos = movimientoRepository.findAllByOrderByFechaDesc();
        } else if (actual.getBodega() != null) {
            movimientos = movimientoRepository.findByBodega(actual.getBodega().getId());
        } else {
            movimientos = List.of();
        }
        return movimientos.stream().map(MovimientoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public MovimientoResponse obtener(Long id) {
        Movimiento movimiento = movimientoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Movimiento no encontrado con id " + id));
        Usuario actual = usuarioActualService.obtener();
        if (actual.getRol() != Rol.ADMIN && !involucraBodega(movimiento, actual.getBodega())) {
            throw new ForbiddenException("Solo puedes consultar movimientos de tu bodega");
        }
        return MovimientoResponse.from(movimiento);
    }

    private void validarBodegasSegunTipo(MovimientoRequest request) {
        Long origen = request.bodegaOrigenId();
        Long destino = request.bodegaDestinoId();
        switch (request.tipo()) {
            case ENTRADA -> {
                if (destino == null) throw new BusinessException("Una ENTRADA requiere bodega destino");
                if (origen != null) throw new BusinessException("Una ENTRADA no lleva bodega origen");
            }
            case SALIDA -> {
                if (origen == null) throw new BusinessException("Una SALIDA requiere bodega origen");
                if (destino != null) throw new BusinessException("Una SALIDA no lleva bodega destino");
            }
            case TRANSFERENCIA -> {
                if (origen == null || destino == null) {
                    throw new BusinessException("Una TRANSFERENCIA requiere bodega origen y bodega destino");
                }
                if (origen.equals(destino)) {
                    throw new BusinessException("La bodega origen y destino no pueden ser la misma");
                }
            }
        }
    }

    private void validarProductosRepetidos(List<DetalleMovimientoRequest> detalles) {
        Set<Long> vistos = new HashSet<>();
        for (DetalleMovimientoRequest detalle : detalles) {
            if (!vistos.add(detalle.productoId())) {
                throw new BusinessException("El producto con id " + detalle.productoId() + " está repetido en el movimiento");
            }
        }
    }

    private void validarCapacidad(Bodega destino, List<DetalleMovimientoRequest> detalles) {
        long ocupado = inventarioRepository.sumarCantidadPorBodega(destino.getId());
        int entrante = detalles.stream().mapToInt(DetalleMovimientoRequest::cantidad).sum();
        if (ocupado + entrante > destino.getCapacidad()) {
            throw new BusinessException("La bodega " + destino.getNombre() + " no tiene capacidad suficiente: ocupado "
                    + ocupado + ", capacidad " + destino.getCapacidad() + ", entrante " + entrante);
        }
    }

    private void restarStock(Bodega bodega, Producto producto, int cantidad) {
        InventarioBodega inventario = inventarioRepository.findByBodegaIdAndProductoId(bodega.getId(), producto.getId())
                .orElseThrow(() -> new BusinessException("La bodega " + bodega.getNombre() + " no tiene el producto " + producto.getNombre()));
        if (inventario.getCantidad() < cantidad) {
            throw new BusinessException("Stock insuficiente de " + producto.getNombre() + " en " + bodega.getNombre()
                    + ": disponible " + inventario.getCantidad() + ", solicitado " + cantidad);
        }
        inventario.setCantidad(inventario.getCantidad() - cantidad);
        inventarioRepository.save(inventario);
    }

    private void sumarStock(Bodega bodega, Producto producto, int cantidad) {
        InventarioBodega inventario = inventarioRepository.findByBodegaIdAndProductoId(bodega.getId(), producto.getId())
                .orElseGet(() -> new InventarioBodega(null, bodega, producto, 0));
        inventario.setCantidad(inventario.getCantidad() + cantidad);
        inventarioRepository.save(inventario);
    }

    private boolean involucraBodega(Movimiento movimiento, Bodega bodega) {
        if (bodega == null) return false;
        Long id = bodega.getId();
        return (movimiento.getBodegaOrigen() != null && movimiento.getBodegaOrigen().getId().equals(id))
                || (movimiento.getBodegaDestino() != null && movimiento.getBodegaDestino().getId().equals(id));
    }
}
