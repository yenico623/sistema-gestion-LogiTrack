package com.logitrack.service;

import com.logitrack.dto.response.UsuarioResponse;
import com.logitrack.exception.BusinessException;
import com.logitrack.exception.ResourceNotFoundException;
import com.logitrack.model.Bodega;
import com.logitrack.model.Usuario;
import com.logitrack.model.enums.EstadoUsuario;
import com.logitrack.model.enums.Rol;
import com.logitrack.repository.BodegaRepository;
import com.logitrack.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final BodegaRepository bodegaRepository;
    private final UsuarioActualService usuarioActualService;

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(EstadoUsuario estado, Long bodegaId) {
        usuarioActualService.validarAdmin();
        return usuarioRepository.findAll().stream()
                .filter(u -> estado == null || u.getEstado() == estado)
                .filter(u -> bodegaId == null || (u.getBodega() != null && u.getBodega().getId().equals(bodegaId)))
                .map(UsuarioResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse perfil() {
        return UsuarioResponse.from(usuarioActualService.obtener());
    }

    @Transactional
    public UsuarioResponse aceptar(Long id, Long bodegaId) {
        usuarioActualService.validarAdmin();
        Usuario usuario = buscar(id);
        if (usuario.getEstado() != EstadoUsuario.PENDIENTE) {
            throw new BusinessException("Solo se pueden aceptar usuarios en estado PENDIENTE");
        }
        if (bodegaId != null) {
            Bodega bodega = bodegaRepository.findById(bodegaId)
                    .orElseThrow(() -> new ResourceNotFoundException("Bodega no encontrada con id " + bodegaId));
            usuario.setBodega(bodega);
        }
        usuario.setEstado(EstadoUsuario.ACEPTADO);
        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }

    @Transactional
    public void declinar(Long id) {
        usuarioActualService.validarAdmin();
        Usuario usuario = buscar(id);
        if (usuario.getEstado() != EstadoUsuario.PENDIENTE) {
            throw new BusinessException("Solo se pueden declinar usuarios en estado PENDIENTE");
        }
        usuarioRepository.delete(usuario);
    }

    @Transactional
    public UsuarioResponse despedir(Long id) {
        usuarioActualService.validarAdmin();
        Usuario usuario = buscar(id);
        if (usuario.getRol() == Rol.ADMIN) {
            throw new BusinessException("No se puede despedir a un administrador");
        }
        if (usuario.getEstado() != EstadoUsuario.ACEPTADO) {
            throw new BusinessException("Solo se pueden despedir usuarios en estado ACEPTADO");
        }
        usuario.setEstado(EstadoUsuario.DESPEDIDO);
        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id " + id));
    }
}
