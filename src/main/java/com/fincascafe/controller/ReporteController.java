package com.fincascafe.controller;

import com.fincascafe.service.ReporteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/reportes")
@CrossOrigin(origins = "*")
@PreAuthorize("hasAnyAuthority('ADMIN', 'CAMPESINO')")
public class ReporteController {

    @Autowired
    private ReporteService reporteService;

    @GetMapping("/estadisticas")
    public ResponseEntity<Map<String, Object>> obtenerEstadisticasGenerales() {
        return ResponseEntity.ok(reporteService.obtenerEstadisticasGenerales());
    }

    @GetMapping("/ventas-por-municipio")
    public ResponseEntity<?> obtenerVentasPorMunicipio() {
        return ResponseEntity.ok(reporteService.obtenerVentasPorMunicipio());
    }

    @GetMapping("/productos-mas-vendidos")
    public ResponseEntity<?> obtenerProductosMasVendidos(
            @RequestParam(defaultValue = "10") int limite) {
        return ResponseEntity.ok(reporteService.obtenerProductosMasVendidos(limite));
    }

    @GetMapping("/ventas-por-fecha")
    public ResponseEntity<?> obtenerVentasPorFecha(
            @RequestParam(required = false) String fechaInicio,
            @RequestParam(required = false) String fechaFin) {
        return ResponseEntity.ok(reporteService.obtenerVentasPorFecha(fechaInicio, fechaFin));
    }

    @GetMapping("/reporte-finca/{fincaId}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'CAMPESINO')")
    public ResponseEntity<?> obtenerReporteFinca(@PathVariable Long fincaId) {
        return ResponseEntity.ok(reporteService.obtenerReporteFinca(fincaId));
    }
}
