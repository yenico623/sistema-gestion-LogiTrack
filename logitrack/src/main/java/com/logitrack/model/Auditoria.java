package com.logitrack.model;

import com.logitrack.model.enums.TipoOperacion;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private TipoOperacion tipoOperacion;

    private String entidad;

    private Long entidadId;

    private String usuario;

    private LocalDateTime fecha;

    @Column(columnDefinition = "JSON")
    private String valorAnterior;

    @Column(columnDefinition = "JSON")
    private String valorNuevo;
}