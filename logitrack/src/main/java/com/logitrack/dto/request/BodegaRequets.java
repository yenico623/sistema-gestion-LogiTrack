package com.logitrack.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record BodegaRequets(
        @NotBlank(message = "[!] ERROR: El nombre de la bodega es obligatorio.")
        @Size(max = 100, message = "[!] ERROR: El nombre de la bodega no puede superar los 100 caracteres")
        String nombre,
        @NotBlank(message = "[!] ERROR: La direccion es obligatoria.")
        @Size(max = 100, message = "[!] ERROR: La direccion no puede superar los 100 caracteres")
        String direccion,
        @NotNull(message = "[!] ERROR: La capacidad no puede ser nula.")
        @Positive(message = "[!] ERROR: La cantida de debe de ser mayor a 0")
        Integer capacidad,

        @NotBlank(message = "[!] ERROR: La cuidad es obligatoria.")
        @NotNull(message = "[!] ERROR: La cuidad no puede ser nula.")
        Long cuidadId,
        Long encargadoId
) {
}
