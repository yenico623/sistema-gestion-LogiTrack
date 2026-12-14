package com.logitrack.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;
import com.logitrack.audit.AuditoriaListener;
@EntityListeners(AuditoriaListener.class)
@Entity
@Table(name = "inventario_bodega")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class InventarioBodega {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "[!] ERROR: La bodega es obligatoria")
    @ManyToOne
    @JoinColumn(name = "bodega_id", nullable = false)
    private Bodega bodega;

    @NotNull(message = "[!] ERROR: El producto es obligatorio")
    @ManyToOne
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @NotNull(message = "[!] ERROR: La cantidad es obligatoria")
    @PositiveOrZero(message = "La cantidad no puede ser negativa")
    private Integer cantidad;
}