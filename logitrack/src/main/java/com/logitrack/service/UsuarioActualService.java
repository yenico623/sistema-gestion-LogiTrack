package com.logitrack.service;

import com.logitrack.exception.ForbiddenException;
import com.logitrack.exception.ResourceNotFoundException;
import com.logitrack.model.Usuario;
import com.logitrack.model.enums.Rol;
import com.logitrack.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioActualService {

    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public Usuario obtener() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario autenticado no encontrado"));
    }

    @Transactional(readOnly = true)
    public boolean esAdmin() {
        return obtener().getRol() == Rol.ADMIN;
    }

    @Transactional(readOnly = true)
    public void validarAdmin() {
        if (!esAdmin()) {
            throw new ForbiddenException("Solo el administrador puede realizar esta acción");
        }
    }
}