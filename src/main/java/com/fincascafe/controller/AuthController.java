package com.fincascafe.controller;

import com.fincascafe.dto.LoginRequest;
import com.fincascafe.dto.LoginResponse;
import com.fincascafe.dto.RegistroRequest;
import com.fincascafe.model.Usuario;
import com.fincascafe.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/registro")
    public ResponseEntity<?> registrarUsuario(@Valid @RequestBody RegistroRequest request) {
        try {
            LoginResponse response = authService.registrarUsuario(request);
            
            Map<String, Object> responseBody = new HashMap<>();
            responseBody.put("mensaje", "Usuario registrado exitosamente");
            responseBody.put("token", response.getToken());
            responseBody.put("usuario", Map.of(
                "id", response.getId(),
                "nombreCompleto", response.getNombreCompleto(),
                "email", response.getEmail(),
                "tipoUsuario", response.getTipoUsuario()
            ));
            
            return ResponseEntity.status(HttpStatus.CREATED).body(responseBody);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            LoginResponse response = authService.login(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Credenciales inválidas"));
        }
    }

    @GetMapping("/perfil")
    public ResponseEntity<?> obtenerPerfil() {
        try {
            Usuario usuario = authService.obtenerUsuarioActual();
            
            Map<String, Object> perfil = new HashMap<>();
            perfil.put("id", usuario.getId());
            perfil.put("nombreCompleto", usuario.getNombreCompleto());
            perfil.put("email", usuario.getEmail());
            perfil.put("telefono", usuario.getTelefono());
            perfil.put("direccion", usuario.getDireccion());
            perfil.put("tipoUsuario", usuario.getTipoUsuario());
            perfil.put("fechaRegistro", usuario.getFechaRegistro());
            
            return ResponseEntity.ok(perfil);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
