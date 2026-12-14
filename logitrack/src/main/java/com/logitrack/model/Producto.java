package com.logitrack.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;
import com.logitrack.audit.AuditoriaListener;
@EntityListeners(AuditoriaListener.class)
@Entity
@Table(name = "producto")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "[!] ERROR: El SKU es obligatorio")
    @Size(max = 30, message = "[!] ERROR: El SKU no puede superar 30 caracteres")
    private String sku;

    @NotBlank(message = "[!] ERROR: El nombre del producto es obligatorio")
    @Size(max = 120, message = "[!] ERROR: El nombre del producto no puede superar 120 caracteres")
    private String nombre;

    @NotNull(message = "[!] ERROR: El precio es obligatorio")
    @PositiveOrZero(message = "[!] ERROR: El precio no puede ser negativo")
    private BigDecimal precio;

    @NotNull(message = "[!] ERROR: La categoría es obligatoria")
    @ManyToOne
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;
}