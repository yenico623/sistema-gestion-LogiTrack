package com.logitrack.controller;

import com.logitrack.dto.response.AuditoriaResponse;
import com.logitrack.model.enums.TipoOperacion;
import com.logitrack.service.AuditoriaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Auditorías", description = "Consulta del historial de cambios (solo admin)")
@RestController
@RequestMapping("/auditorias")
@RequiredArgsConstructor
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    @GetMapping
    public ResponseEntity<List<AuditoriaResponse>> listar(
            @RequestParam(required = false) String usuario,
            @RequestParam(required = false) TipoOperacion tipo) {
        return ResponseEntity.ok(auditoriaService.listar(usuario, tipo));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AuditoriaResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(auditoriaService.obtener(id));
    }
}