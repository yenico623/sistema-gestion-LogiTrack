package com.logitrack.service;

import com.logitrack.dto.request.LoginRequest;
import com.logitrack.dto.request.RegisterRequest;
import com.logitrack.dto.response.AuthResponse;
import com.logitrack.dto.response.BodegaResponse;
import com.logitrack.dto.response.UsuarioResponse;
import com.logitrack.exception.BusinessException;
import com.logitrack.exception.ForbiddenException;
import com.logitrack.exception.ResourceNotFoundException;
import com.logitrack.model.Bodega;
import com.logitrack.model.Usuario;
import com.logitrack.model.enums.EstadoUsuario;
import com.logitrack.model.enums.Rol;
import com.logitrack.repository.BodegaRepository;
import com.logitrack.repository.UsuarioRepository;
import com.logitrack.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final BodegaRepository bodegaRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public UsuarioResponse registrar(RegisterRequest request) {
        if (usuarioRepository.existsByUsername(request.username())) {
            throw new BusinessException("El username " + request.username() + " ya está registrado");
        }
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new BusinessException("El email " + request.email() + " ya está registrado");
        }
        if (usuarioRepository.existsByDocumento(request.documento())) {
            throw new BusinessException("El documento " + request.documento() + " ya está registrado");
        }
        Bodega bodega = bodegaRepository.findById(request.bodegaId())
                .orElseThrow(() -> new ResourceNotFoundException("Bodega no encontrada con id " + request.bodegaId()));

        Usuario usuario = new Usuario();
        usuario.setNombre(request.nombre());
        usuario.setDocumento(request.documento());
        usuario.setEmail(request.email());
        usuario.setUsername(request.username());
        usuario.setPassword(passwordEncoder.encode(request.password()));
        usuario.setRol(Rol.EMPLEADO);
        usuario.setEstado(EstadoUsuario.PENDIENTE);
        usuario.setBodega(bodega);
        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByUsername(request.username())
                .orElseThrow(() -> new BadCredentialsException("Usuario o contraseña incorrectos"));
        if (usuario.getEstado() == EstadoUsuario.PENDIENTE) {
            throw new ForbiddenException("Tu registro está pendiente de aprobación por el administrador");
        }
        if (usuario.getEstado() == EstadoUsuario.DESPEDIDO) {
            throw new ForbiddenException("El usuario está inactivo");
        }
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));

        String token = jwtService.generarToken(usuario);
        return new AuthResponse(
                token,
                "Bearer",
                usuario.getId(),
                usuario.getUsername(),
                usuario.getNombre(),
                usuario.getRol().name(),
                usuario.getBodega() != null ? usuario.getBodega().getId() : null,
                usuario.getBodega() != null ? usuario.getBodega().getNombre() : null
        );
    }

    @Transactional(readOnly = true)
    public List<BodegaResponse> bodegasDisponibles() {
        return bodegaRepository.findAll().stream().map(BodegaResponse::from).toList();
    }
}
