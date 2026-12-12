package com.logitrack.controller;

import com.logitrack.dto.request.BodegaRequest;
import com.logitrack.dto.response.BodegaResponse;
import com.logitrack.dto.response.InventarioResponse;
import com.logitrack.service.BodegaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
@Tag(name = "Bodegas", description = "Gestión de bodegas e inventario por bodega.")
@RestController
@RequestMapping("/bodegas")
@RequiredArgsConstructor
public class BodegaController {

    private final BodegaService bodegaService;

    @GetMapping
    public ResponseEntity<List<BodegaResponse>> listar(@RequestParam(required = false) Long ciudadId) {
        return ResponseEntity.ok(bodegaService.listar(ciudadId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BodegaResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(bodegaService.obtener(id));
    }

    @GetMapping("/{id}/inventario")
    public ResponseEntity<List<InventarioResponse>> inventario(@PathVariable Long id) {
        return ResponseEntity.ok(bodegaService.inventario(id));
    }

    @PostMapping
    public ResponseEntity<BodegaResponse> crear(@Valid @RequestBody BodegaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bodegaService.crear(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BodegaResponse> actualizar(@PathVariable Long id, @Valid @RequestBody BodegaRequest request) {
        return ResponseEntity.ok(bodegaService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        bodegaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}