package com.logitrack.service;

import com.logitrack.dto.request.BodegaRequest;
import com.logitrack.dto.response.BodegaResponse;
import com.logitrack.dto.response.InventarioResponse;
import com.logitrack.exception.BusinessException;
import com.logitrack.exception.ForbiddenException;
import com.logitrack.exception.ResourceNotFoundException;
import com.logitrack.model.Bodega;
import com.logitrack.model.Ciudad;
import com.logitrack.model.Usuario;
import com.logitrack.model.enums.EstadoUsuario;
import com.logitrack.model.enums.Rol;
import com.logitrack.repository.BodegaRepository;
import com.logitrack.repository.CiudadRepository;
import com.logitrack.repository.InventarioBodegaRepository;
import com.logitrack.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BodegaService {

    private final BodegaRepository bodegaRepository;
    private final CiudadRepository ciudadRepository;
    private final UsuarioRepository usuarioRepository;
    private final InventarioBodegaRepository inventarioRepository;
    private final UsuarioActualService usuarioActualService;

    @Transactional(readOnly = true)
    public List<BodegaResponse> listar(Long ciudadId) {
        Usuario actual = usuarioActualService.obtener();
        if (actual.getRol() != Rol.ADMIN) {
            return actual.getBodega() == null
                    ? List.of()
                    : List.of(BodegaResponse.from(actual.getBodega()));
        }
        List<Bodega> bodegas = ciudadId == null
                ? bodegaRepository.findAll()
                : bodegaRepository.findByCiudadId(ciudadId);
        return bodegas.stream().map(BodegaResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public BodegaResponse obtener(Long id) {
        validarAcceso(id);
        return BodegaResponse.from(buscarEntidad(id));
    }

    @Transactional(readOnly = true)
    public Bodega buscarEntidad(Long id) {
        return bodegaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bodega no encontrada con id " + id));
    }

    @Transactional
    public BodegaResponse crear(BodegaRequest request) {
        usuarioActualService.validarAdmin();
        if (bodegaRepository.existsByNombreIgnoreCase(request.nombre())) {
            throw new BusinessException("Ya existe una bodega con el nombre " + request.nombre());
        }
        Bodega bodega = new Bodega();
        aplicarDatos(bodega, request);
        return BodegaResponse.from(bodegaRepository.save(bodega));
    }

    @Transactional
    public BodegaResponse actualizar(Long id, BodegaRequest request) {
        usuarioActualService.validarAdmin();
        Bodega bodega = buscarEntidad(id);
        if (bodegaRepository.existsByNombreIgnoreCaseAndIdNot(request.nombre(), id)) {
            throw new BusinessException("Ya existe una bodega con el nombre " + request.nombre());
        }
        aplicarDatos(bodega, request);
        return BodegaResponse.from(bodegaRepository.save(bodega));
    }

    @Transactional
    public void eliminar(Long id) {
        usuarioActualService.validarAdmin();
        buscarEntidad(id);
        if (inventarioRepository.existsByBodegaId(id)) {
            throw new BusinessException("No se puede eliminar la bodega porque tiene inventario registrado");
        }
        if (!usuarioRepository.findByBodegaId(id).isEmpty()) {
            throw new BusinessException("No se puede eliminar la bodega porque tiene empleados asignados");
        }
        bodegaRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<InventarioResponse> inventario(Long id) {
        validarAcceso(id);
        buscarEntidad(id);
        return inventarioRepository.findByBodegaId(id).stream()
                .map(InventarioResponse::from)
                .toList();
    }

    public void validarAcceso(Long bodegaId) {
        Usuario actual = usuarioActualService.obtener();
        if (actual.getRol() == Rol.ADMIN) {
            return;
        }
        if (actual.getBodega() == null || !actual.getBodega().getId().equals(bodegaId)) {
            throw new ForbiddenException("Solo puedes consultar la información de tu bodega");
        }
    }

    private void aplicarDatos(Bodega bodega, BodegaRequest request) {
        Ciudad ciudad = ciudadRepository.findById(request.ciudadId())
                .orElseThrow(() -> new ResourceNotFoundException("Ciudad no encontrada con id " + request.ciudadId()));
        bodega.setNombre(request.nombre());
        bodega.setDireccion(request.direccion());
        bodega.setCapacidad(request.capacidad());
        bodega.setCiudad(ciudad);
        if (request.encargadoId() != null) {
            Usuario encargado = usuarioRepository.findById(request.encargadoId())
                    .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id " + request.encargadoId()));
            if (encargado.getEstado() != EstadoUsuario.ACEPTADO) {
                throw new BusinessException("El encargado debe ser un usuario aceptado");
            }
            bodega.setEncargado(encargado);
        } else {
            bodega.setEncargado(null);
        }
    }
}