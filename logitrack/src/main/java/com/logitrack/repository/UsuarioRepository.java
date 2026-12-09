package com.logitrack.repository;

import com.logitrack.model.Usuario;
import com.logitrack.model.enums.EstadoUsuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByDocumento(String documento);

    List<Usuario> findByEstado(EstadoUsuario estado);

    List<Usuario> findByBodegaId(Long bodegaId);
}
