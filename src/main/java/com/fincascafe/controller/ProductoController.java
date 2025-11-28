package com.fincascafe.controller;

import com.fincascafe.model.Producto;
import com.fincascafe.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "*")
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @GetMapping
    public ResponseEntity<List<Producto>> obtenerTodos() {
        return ResponseEntity.ok(productoService.obtenerTodosLosProductos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Producto> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(productoService.obtenerProductoPorId(id));
    }

    @GetMapping("/finca/{fincaId}")
    public ResponseEntity<List<Producto>> obtenerPorFinca(@PathVariable Long fincaId) {
        return ResponseEntity.ok(productoService.obtenerProductosPorFinca(fincaId));
    }

    @GetMapping("/disponibles")
    public ResponseEntity<List<Producto>> obtenerDisponibles() {
        return ResponseEntity.ok(productoService.obtenerProductosDisponibles());
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('CAMPESINO', 'ADMIN')")
    public ResponseEntity<Producto> crear(@Valid @RequestBody Producto producto,
                                           @RequestParam Long fincaId) {
        Producto nuevoProducto = productoService.crearProducto(producto, fincaId);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoProducto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('CAMPESINO', 'ADMIN')")
    public ResponseEntity<Producto> actualizar(@PathVariable Long id,
                                                 @Valid @RequestBody Producto producto) {
        return ResponseEntity.ok(productoService.actualizarProducto(id, producto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('CAMPESINO', 'ADMIN')")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        productoService.eliminarProducto(id);
        return ResponseEntity.ok(Map.of("mensaje", "Producto eliminado exitosamente"));
    }
}
