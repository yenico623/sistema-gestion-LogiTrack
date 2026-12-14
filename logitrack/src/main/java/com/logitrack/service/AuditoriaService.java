package com.logitrack.service;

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

@Service
@RequiredArgsConstructor
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;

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