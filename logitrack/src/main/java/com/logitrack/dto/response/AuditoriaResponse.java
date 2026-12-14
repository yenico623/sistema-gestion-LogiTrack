package com.logitrack.dto.response;

import com.fasterxml.jackson.annotation.JsonRawValue;
import com.logitrack.model.Auditoria;

import java.time.LocalDateTime;

public record AuditoriaResponse(
        Long id,
        String tipoOperacion,
        String entidad,
        Long entidadId,
        String usuario,
        LocalDateTime fecha,
        @JsonRawValue String valorAnterior,
        @JsonRawValue String valorNuevo
) {
    public static AuditoriaResponse from(Auditoria a) {
        return new AuditoriaResponse(
                a.getId(),
                a.getTipoOperacion().name(),
                a.getEntidad(),
                a.getEntidadId(),
                a.getUsuario(),
                a.getFecha(),
                a.getValorAnterior(),
                a.getValorNuevo()
        );
    }
}