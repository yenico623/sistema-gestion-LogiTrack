package com.logitrack.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;
import com.logitrack.audit.AuditoriaListener;
@EntityListeners(AuditoriaListener.class)
@Entity
@Table(name = "bodega")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Bodega {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "[!] ERROR: El nombre de la bodega es obligatorio")
    @Size(max = 100, message = "[!] ERROR: El nombre de la bodega no puede superar 100 caracteres")
    private String nombre;

    @NotBlank(message = "[!] ERROR: La dirección es obligatoria")
    @Size(max = 150, message = "[!] ERROR: La dirección no puede superar 150 caracteres")
    private String direccion;

    @NotNull(message = "[!] ERROR: La capacidad es obligatoria")
    @Positive(message = "[!] ERROR: La capacidad debe ser mayor a 0")
    private Integer capacidad;

    @NotNull(message = "[!] ERROR: La ciudad es obligatoria")
    @ManyToOne
    @JoinColumn(name = "ciudad_id", nullable = false)
    private Ciudad ciudad;

    @ManyToOne
    @JoinColumn(name = "encargado_id")
    private Usuario encargado;
}