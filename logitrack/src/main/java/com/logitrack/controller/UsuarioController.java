package com.logitrack.controller;

import com.logitrack.dto.response.UsuarioResponse;
import com.logitrack.model.enums.EstadoUsuario;
import com.logitrack.service.UsuarioService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Usuarios", description = "Panel admin: aceptar, declinar y despedir usuarios")
@RestController
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    public ResponseEntity<List<UsuarioResponse>> listar(
            @RequestParam(required = false) EstadoUsuario estado,
            @RequestParam(required = false) Long bodegaId) {
        return ResponseEntity.ok(usuarioService.listar(estado, bodegaId));
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioResponse> perfil() {
        return ResponseEntity.ok(usuarioService.perfil());
    }

    @PutMapping("/{id}/aceptar")
    public ResponseEntity<UsuarioResponse> aceptar(
            @PathVariable Long id,
            @RequestParam(required = false) Long bodegaId) {
        return ResponseEntity.ok(usuarioService.aceptar(id, bodegaId));
    }

    @DeleteMapping("/{id}/declinar")
    public ResponseEntity<Void> declinar(@PathVariable Long id) {
        usuarioService.declinar(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/despedir")
    public ResponseEntity<UsuarioResponse> despedir(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.despedir(id));
    }
}
