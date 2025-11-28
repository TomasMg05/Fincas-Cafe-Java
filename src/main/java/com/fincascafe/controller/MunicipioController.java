package com.fincascafe.controller;

import com.fincascafe.model.Municipio;
import com.fincascafe.service.MunicipioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/municipios")
@CrossOrigin(origins = "*")
public class MunicipioController {

    @Autowired
    private MunicipioService municipioService;

    @GetMapping
    public ResponseEntity<List<Municipio>> obtenerTodos() {
        return ResponseEntity.ok(municipioService.obtenerTodosLosMunicipios());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Municipio> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(municipioService.obtenerMunicipioPorId(id));
    }

    @GetMapping("/departamento/{departamento}")
    public ResponseEntity<List<Municipio>> obtenerPorDepartamento(@PathVariable String departamento) {
        return ResponseEntity.ok(municipioService.obtenerMunicipiosPorDepartamento(departamento));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Municipio> crear(@Valid @RequestBody Municipio municipio) {
        Municipio nuevoMunicipio = municipioService.crearMunicipio(municipio);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoMunicipio);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Municipio> actualizar(@PathVariable Long id, 
                                                  @Valid @RequestBody Municipio municipio) {
        return ResponseEntity.ok(municipioService.actualizarMunicipio(id, municipio));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        municipioService.eliminarMunicipio(id);
        return ResponseEntity.ok(Map.of("mensaje", "Municipio eliminado exitosamente"));
    }
}
