package com.fincascafe.controller;

import com.fincascafe.dto.CompraRequest;
import com.fincascafe.model.Compra;
import com.fincascafe.model.Usuario;
import com.fincascafe.repository.UsuarioRepository;
import com.fincascafe.service.CompraService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/compras")
@CrossOrigin(origins = "*")
public class CompraController {

    @Autowired
    private CompraService compraService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @GetMapping("/{id}")
    public ResponseEntity<Compra> obtenerCompraPorId(@PathVariable Long id) {
        return ResponseEntity.ok(compraService.obtenerCompraPorId(id));
    }

    @GetMapping("/mis-compras")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Compra>> obtenerMisCompras(@AuthenticationPrincipal UserDetails userDetails) {
        Usuario usuario = usuarioRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return ResponseEntity.ok(compraService.obtenerMisCompras(usuario.getId()));
    }

    @PostMapping
    public ResponseEntity<Compra> crearCompra(@RequestBody CompraRequest request) {
        Compra compra = compraService.realizarCompra(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(compra);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Compra>> obtenerTodas() {
        return ResponseEntity.ok(compraService.obtenerTodasLasCompras());
    }
}
