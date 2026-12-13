package com.logitrack.controller;

import com.logitrack.dto.request.LoginRequest;
import com.logitrack.dto.request.RegisterRequest;
import com.logitrack.dto.response.AuthResponse;
import com.logitrack.dto.response.BodegaResponse;
import com.logitrack.dto.response.UsuarioResponse;
import com.logitrack.service.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Autenticación", description = "Registro, login y bodegas disponibles para el registro")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @GetMapping("/bodegas")
    public ResponseEntity<List<BodegaResponse>> bodegasDisponibles() {
        return ResponseEntity.ok(authService.bodegasDisponibles());
    }
}