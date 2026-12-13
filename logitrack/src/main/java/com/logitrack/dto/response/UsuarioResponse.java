package com.logitrack.dto.response;

import com.logitrack.model.Usuario;

import java.time.LocalDateTime;

public record UsuarioResponse(
        Long id,
        String nombre,
        String documento,
        String email,
        String username,
        String rol,
        String estado,
        Long bodegaId,
        String bodega,
        LocalDateTime fechaRegistro
) {
    public static UsuarioResponse from(Usuario u) {
        return new UsuarioResponse(
                u.getId(),
                u.getNombre(),
                u.getDocumento(),
                u.getEmail(),
                u.getUsername(),
                u.getRol().name(),
                u.getEstado().name(),
                u.getBodega() != null ? u.getBodega().getId() : null,
                u.getBodega() != null ? u.getBodega().getNombre() : null,
                u.getFechaRegistro()
        );
    }
}