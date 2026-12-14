package com.logitrack.service;

import com.logitrack.dto.response.AuditoriaResponse;
import com.logitrack.exception.ResourceNotFoundException;
import com.logitrack.model.Auditoria;
import com.logitrack.model.enums.TipoOperacion;
import com.logitrack.repository.AuditoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;
    private final UsuarioActualService usuarioActualService;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrar(TipoOperacion tipo, String entidad, Long entidadId, String antes, String despues) {
        Auditoria auditoria = new Auditoria();
        auditoria.setTipoOperacion(tipo);
        auditoria.setEntidad(entidad);
        auditoria.setEntidadId(entidadId);
        auditoria.setUsuario(usuarioActual());
        auditoria.setFecha(LocalDateTime.now());
        auditoria.setValorAnterior(antes);
        auditoria.setValorNuevo(despues);
        auditoriaRepository.save(auditoria);
    }

    @Transactional(readOnly = true)
    public List<AuditoriaResponse> listar(String usuario, TipoOperacion tipo) {
        usuarioActualService.validarAdmin();
        List<Auditoria> auditorias;
        if (usuario != null && tipo != null) {
            auditorias = auditoriaRepository.findByUsuarioAndTipoOperacionOrderByFechaDesc(usuario, tipo);
        } else if (usuario != null) {
            auditorias = auditoriaRepository.findByUsuarioOrderByFechaDesc(usuario);
        } else if (tipo != null) {
            auditorias = auditoriaRepository.findByTipoOperacionOrderByFechaDesc(tipo);
        } else {
            auditorias = auditoriaRepository.findAllByOrderByFechaDesc();
        }
        return auditorias.stream().map(AuditoriaResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public AuditoriaResponse obtener(Long id) {
        usuarioActualService.validarAdmin();
        return auditoriaRepository.findById(id)
                .map(AuditoriaResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Auditoría no encontrada con id " + id));
    }

    private String usuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return "SISTEMA";
        }
        if (auth instanceof AnonymousAuthenticationToken) {
            return "ANONIMO";
        }
        return auth.getName();
    }
}