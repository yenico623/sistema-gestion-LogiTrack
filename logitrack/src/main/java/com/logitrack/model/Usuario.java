package com.logitrack.model;

import com.logitrack.model.enums.EstadoUsuario;
import com.logitrack.model.enums.Rol;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;
import com.logitrack.audit.AuditoriaListener;
@EntityListeners(AuditoriaListener.class)
@Entity
@Table(name = "usuario")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "[!] ERROR: El nombre es obligatorio")
    @Size(max = 100, message = "[!] ERROR: El nombre no puede superar 100 caracteres")
    private String nombre;

    @NotBlank(message = "[!] ERROR: El documento es obligatorio")
    @Size(min = 5, max = 20, message = "[!] ERROR: El documento debe tener entre 5 y 20 caracteres")
    private String documento;

    @NotBlank(message = "[!] ERROR: El email es obligatorio")
    @Email(message = "[!] ERROR: El email no tiene un formato válido")
    @Size(max = 120, message = "[!] ERROR: El email no puede superar 120 caracteres")
    private String email;

    @NotBlank(message = "[!] ERROR: El username es obligatorio")
    @Size(min = 4, max = 50, message = "[!] ERROR: El username debe tener entre 4 y 50 caracteres")
    private String username;

    @NotBlank(message = "[!] ERROR: La contraseña es obligatoria")
    private String password;

    @Enumerated(EnumType.STRING)
    private Rol rol;

    @Enumerated(EnumType.STRING)
    private EstadoUsuario estado;

    @ManyToOne
    @JoinColumn(name = "bodega_id")
    private Bodega bodega;

    private LocalDateTime fechaRegistro;

    @PrePersist
    void prePersist() {
        if (fechaRegistro == null) fechaRegistro = LocalDateTime.now();
        if (rol == null) rol = Rol.EMPLEADO;
        if (estado == null) estado = EstadoUsuario.PENDIENTE;
    }
}