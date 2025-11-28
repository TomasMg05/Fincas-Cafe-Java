package com.fincascafe.controller;

import com.fincascafe.model.Finca;
import com.fincascafe.service.FincaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/fincas")
@CrossOrigin(origins = "*")
public class FincaController {

    @Autowired
    private FincaService fincaService;

    @GetMapping
    public ResponseEntity<List<Finca>> obtenerTodas() {
        return ResponseEntity.ok(fincaService.obtenerTodasLasFincas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Finca> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(fincaService.obtenerFincaPorId(id));
    }

    @GetMapping("/municipio/{municipioId}")
    public ResponseEntity<List<Finca>> obtenerPorMunicipio(@PathVariable Long municipioId) {
        return ResponseEntity.ok(fincaService.obtenerFincasPorMunicipio(municipioId));
    }

    @GetMapping("/mis-fincas")
    @PreAuthorize("hasAnyAuthority('CAMPESINO', 'ADMIN')")
    public ResponseEntity<List<Finca>> obtenerMisFincas() {
        return ResponseEntity.ok(fincaService.obtenerMisFincas());
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('CAMPESINO', 'ADMIN')")
    public ResponseEntity<Finca> crear(@Valid @RequestBody Finca finca,
                                        @RequestParam Long municipioId) {
        Finca nuevaFinca = fincaService.crearFinca(finca, municipioId);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaFinca);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('CAMPESINO', 'ADMIN')")
    public ResponseEntity<Finca> actualizar(@PathVariable Long id,
                                             @Valid @RequestBody Finca finca,
                                             @RequestParam(required = false) Long municipioId) {
        return ResponseEntity.ok(fincaService.actualizarFinca(id, finca, municipioId));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('CAMPESINO', 'ADMIN')")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        fincaService.eliminarFinca(id);
        return ResponseEntity.ok(Map.of("mensaje", "Finca eliminada exitosamente"));
    }
}
