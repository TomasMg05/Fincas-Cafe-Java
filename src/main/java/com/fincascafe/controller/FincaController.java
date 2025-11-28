package com.fincascafe.controller;

import com.fincascafe.model.Finca;
import com.fincascafe.model.Usuario;
import com.fincascafe.repository.UsuarioRepository;
import com.fincascafe.service.FincaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fincas")
@CrossOrigin(origins = "*")
public class FincaController {

    @Autowired
    private FincaService fincaService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @GetMapping
    public ResponseEntity<List<Finca>> obtenerTodas() {
        return ResponseEntity.ok(fincaService.obtenerTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Finca> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(fincaService.obtenerPorId(id));
    }

    @GetMapping("/municipio/{municipioId}")
    public ResponseEntity<List<Finca>> obtenerPorMunicipio(@PathVariable Long municipioId) {
        return ResponseEntity.ok(fincaService.obtenerPorMunicipio(municipioId));
    }

    @GetMapping("/mis-fincas")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Finca>> obtenerMisFincas(@AuthenticationPrincipal UserDetails userDetails) {
        Usuario usuario = usuarioRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        // CORREGIDO - Usar getTipoUsuario() correcto
        if (usuario.getTipoUsuario() == Usuario.TipoUsuario.ADMIN) {
            return ResponseEntity.ok(fincaService.obtenerTodas());
        }
        
        List<Finca> misFincas = fincaService.obtenerFincasPorCampesino(usuario.getId());
        return ResponseEntity.ok(misFincas);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('CAMPESINO')")
    public ResponseEntity<Finca> crear(
            @RequestParam Long municipioId,
            @RequestBody Finca finca) {
        Finca nuevaFinca = fincaService.crear(finca, municipioId);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaFinca);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('CAMPESINO')")
    public ResponseEntity<Finca> actualizar(
            @PathVariable Long id,
            @RequestParam Long municipioId,
            @RequestBody Finca finca,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Usuario usuario = usuarioRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        // CORREGIDO - Usar getTipoUsuario().name()
        Finca fincaActualizada = fincaService.actualizar(
            id, 
            finca, 
            municipioId, 
            usuario.getId(), 
            usuario.getTipoUsuario().name()
        );
        
        return ResponseEntity.ok(fincaActualizada);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        fincaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
