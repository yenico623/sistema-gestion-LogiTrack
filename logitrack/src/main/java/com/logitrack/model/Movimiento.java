package com.logitrack.model;

import com.logitrack.model.enums.TipoMovimiento;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import com.logitrack.audit.AuditoriaListener;
@EntityListeners(AuditoriaListener.class)
@Entity
@Table(name = "movimiento")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Movimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime fecha;

    @NotNull(message = "[!]ERROR: El tipo de movimiento es obligatorio")
    @Enumerated(EnumType.STRING)
    private TipoMovimiento tipo;

    @NotNull(message = "[!]ERROR: El usuario responsable es obligatorio")
    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "bodega_origen_id")
    private Bodega bodegaOrigen;

    @ManyToOne
    @JoinColumn(name = "bodega_destino_id")
    private Bodega bodegaDestino;

    @Size(max = 255, message = "La observación no puede superar 255 caracteres")
    private String observacion;

    @NotEmpty(message = "[!]ERROR: El movimiento debe tener al menos un producto")
    @OneToMany(mappedBy = "movimiento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleMovimiento> detalles = new ArrayList<>();

    @PrePersist
    void prePersist() {
        if (fecha == null) fecha = LocalDateTime.now();
    }
}