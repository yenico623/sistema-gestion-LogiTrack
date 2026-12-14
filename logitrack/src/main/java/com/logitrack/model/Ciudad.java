package com.logitrack.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import com.logitrack.audit.AuditoriaListener;
@EntityListeners(AuditoriaListener.class)

@Entity
@Table(name = "ciudad")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Ciudad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "[!] ERROR: El nombre de la ciudad es obligatorio")
    @Size(max = 80, message = "[!] ERROR: El nombre de la ciudad no puede superar 80 caracteres")
    private String nombre;

    @NotBlank(message = "[!] ERROR: El departamento es obligatorio")
    @Size(max = 80, message = "[!] ERROR: El departamento no puede superar 80 caracteres")
    private String departamento;
}