package com.logitrack.dto.request;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductoRequest(
        @NotBlank(message = "[!]ERROR: El SKU es obligatorio")
        @Size(max = 30, message = "[!]ERROR: El SKU no puede superar 30 caracteres")
        String sku,

        @NotBlank(message = "[!]ERROR: El nombre del producto es obligatorio")
        @Size(max = 120, message = "[!]ERROR: El nombre del producto no puede superar 120 caracteres")
        String nombre,

        @NotNull(message = "[!]ERROR: El precio es obligatorio")
        @PositiveOrZero(message = "[!]ERROR: El precio no puede ser negativo")
        BigDecimal precio,

        @NotNull(message = "[!]ERROR: La categoría es obligatoria")
        Long categoriaId
) {
}