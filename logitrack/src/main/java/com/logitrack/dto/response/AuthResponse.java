package com.logitrack.dto.response;

public record AuthResponse(
        String token,
        String tipo,
        Long usuarioId,
        String username,
        String nombre,
        String rol,
        Long bodegaId,
        String bodega
) {
}