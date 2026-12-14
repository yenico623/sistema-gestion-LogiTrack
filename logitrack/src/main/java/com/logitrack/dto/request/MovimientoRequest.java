package com.logitrack.dto.request;

import com.logitrack.model.enums.TipoMovimiento;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record MovimientoRequest(
        @NotNull(message = "El tipo de movimiento es obligatorio")
        TipoMovimiento tipo,

        Long bodegaOrigenId,

        Long bodegaDestinoId,

        @Size(max = 255, message = "La observación no puede superar 255 caracteres")
        String observacion,

        @NotEmpty(message = "El movimiento debe tener al menos un producto")
        @Valid
        List<DetalleMovimientoRequest> detalles
) {
}
