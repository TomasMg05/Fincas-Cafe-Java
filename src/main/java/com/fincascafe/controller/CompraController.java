package com.fincascafe.controller;

import com.fincascafe.dto.CompraRequest;
import com.fincascafe.model.Compra;
import com.fincascafe.service.CompraService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/compras")
@CrossOrigin(origins = "*")
public class CompraController {

    @Autowired
    private CompraService compraService;

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<List<Compra>> obtenerTodas() {
        return ResponseEntity.ok(compraService.obtenerTodasLasCompras());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Compra> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(compraService.obtenerCompraPorId(id));
    }

    @GetMapping("/mis-compras")
    public ResponseEntity<List<Compra>> obtenerMisCompras() {
        return ResponseEntity.ok(compraService.obtenerMisCompras());
    }

    @PostMapping
    public ResponseEntity<?> crear(@Valid @RequestBody CompraRequest request) {
        try {
            Compra nuevaCompra = compraService.crearCompra(request);
            
            Map<String, Object> response = new HashMap<>();
            response.put("mensaje", "Compra realizada exitosamente. Se han enviado correos de confirmación.");
            response.put("compra", nuevaCompra);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
