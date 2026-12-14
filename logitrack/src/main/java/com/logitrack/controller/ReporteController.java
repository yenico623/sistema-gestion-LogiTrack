package com.logitrack.controller;

import com.logitrack.dto.response.InventarioResponse;
import com.logitrack.dto.response.MovimientoResponse;
import com.logitrack.dto.response.ResumenResponse;
import com.logitrack.service.ReporteService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Reportes", description = "Stock bajo, movimientos por fechas y resumen general")
@RestController
@RequestMapping("/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;

    @GetMapping("/stock-bajo")
    public ResponseEntity<List<InventarioResponse>> stockBajo(@RequestParam(defaultValue = "10") Integer umbral) {
        return ResponseEntity.ok(reporteService.stockBajo(umbral));
    }

    @GetMapping("/movimientos")
    public ResponseEntity<List<MovimientoResponse>> movimientosEntre(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(reporteService.movimientosEntre(inicio, fin));
    }

    @GetMapping("/resumen")
    public ResponseEntity<ResumenResponse> resumen() {
        return ResponseEntity.ok(reporteService.resumen());
    }
}
