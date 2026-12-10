package com.logitrack.dto.response;

import com.logitrack.model.Bodega;

public record BodegaResponse(
        Long id,
        String nombre,
        String direccion,
        Integer capacidad,
        Long ciudadId,
        String ciudad,
        String departamento,
        Long encargadoId,
        String encargado
) {
    public static BodegaResponse from(Bodega b) {
        return new BodegaResponse(
                b.getId(),
                b.getNombre(),
                b.getDireccion(),
                b.getCapacidad(),
                b.getCiudad().getId(),
                b.getCiudad().getNombre(),
                b.getCiudad().getDepartamento(),
                b.getEncargado() != null ? b.getEncargado().getId() : null,
                b.getEncargado() != null ? b.getEncargado().getNombre() : null
        );
    }
}
