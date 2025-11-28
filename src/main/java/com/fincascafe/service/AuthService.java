package com.fincascafe.service;

import com.fincascafe.dto.LoginRequest;
import com.fincascafe.dto.LoginResponse;
import com.fincascafe.dto.RegistroRequest;
import com.fincascafe.exception.UnauthorizedException;
import com.fincascafe.model.Usuario;
import com.fincascafe.repository.UsuarioRepository;
import com.fincascafe.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private EmailService emailService;

    @Transactional
    public LoginResponse registrarUsuario(RegistroRequest request) {
        System.out.println("=== REGISTRO - Inicio ===");
        System.out.println("Email: " + request.getEmail());
        System.out.println("Tipo Usuario: " + request.getTipoUsuario());
        
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new UnauthorizedException("El email ya está registrado");
        }

        Usuario usuario = new Usuario();
        usuario.setNombreCompleto(request.getNombreCompleto());
        usuario.setEmail(request.getEmail());
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        usuario.setTelefono(request.getTelefono());
        usuario.setDireccion(request.getDireccion());
        usuario.setTipoUsuario(Usuario.TipoUsuario.valueOf(request.getTipoUsuario().toUpperCase()));
        usuario.setActivo(true);

        Usuario usuarioGuardado = usuarioRepository.save(usuario);
        System.out.println("Usuario guardado - ID: " + usuarioGuardado.getId());

        // Enviar email de bienvenida (puede fallar sin romper el registro)
        try {
            emailService.enviarEmailBienvenida(usuarioGuardado.getEmail(), usuarioGuardado.getNombreCompleto());
        } catch (Exception e) {
            System.err.println("Error al enviar email de bienvenida (no crítico): " + e.getMessage());
        }

        // Generar token automáticamente
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );

            String token = tokenProvider.generarToken(authentication);
            System.out.println("=== REGISTRO - Token generado exitosamente ===");

            return new LoginResponse(
                token,
                usuarioGuardado.getId(),
                usuarioGuardado.getNombreCompleto(),
                usuarioGuardado.getEmail(),
                usuarioGuardado.getTipoUsuario().name()
            );
        } catch (Exception e) {
            System.err.println("Error al generar token post-registro: " + e.getMessage());
            throw new UnauthorizedException("Usuario creado pero no se pudo generar el token");
        }
    }

    public LoginResponse login(LoginRequest request) {
        System.out.println("=== LOGIN - Inicio ===");
        System.out.println("Email recibido: " + request.getEmail());
        System.out.println("Password recibido (length): " + (request.getPassword() != null ? request.getPassword().length() : "null"));
        
        try {
            // Verificar que el usuario existe en BD antes de autenticar
            Usuario usuarioBD = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    System.err.println("ERROR: Usuario no encontrado en BD: " + request.getEmail());
                    return new BadCredentialsException("Usuario no encontrado");
                });
            
            System.out.println("Usuario encontrado en BD - ID: " + usuarioBD.getId());
            System.out.println("Email en BD: " + usuarioBD.getEmail());
            System.out.println("Hash password en BD (primeros 20 chars): " + usuarioBD.getPassword().substring(0, 20));
            System.out.println("Tipo Usuario: " + usuarioBD.getTipoUsuario());
            System.out.println("Activo: " + usuarioBD.getActivo());
            System.out.println("Enabled: " + usuarioBD.isEnabled());
            System.out.println("Account Non Locked: " + usuarioBD.isAccountNonLocked());
            
            // Intentar autenticación
            System.out.println("Intentando autenticación con AuthenticationManager...");
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );

            System.out.println("=== Autenticación EXITOSA ===");
            System.out.println("Principal: " + authentication.getPrincipal().getClass().getName());
            System.out.println("Authenticated: " + authentication.isAuthenticated());
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
            String token = tokenProvider.generarToken(authentication);
            
            System.out.println("Token generado (primeros 50 chars): " + token.substring(0, Math.min(50, token.length())));

            Usuario usuario = (Usuario) authentication.getPrincipal();

            LoginResponse response = new LoginResponse(
                token,
                usuario.getId(),
                usuario.getNombreCompleto(),
                usuario.getEmail(),
                usuario.getTipoUsuario().name()
            );
            
            System.out.println("=== LOGIN - Completado exitosamente ===");
            return response;
            
        } catch (BadCredentialsException e) {
            System.err.println("=== LOGIN FALLIDO - Bad Credentials ===");
            System.err.println("Mensaje: " + e.getMessage());
            e.printStackTrace();
            throw new UnauthorizedException("Credenciales inválidas");
        } catch (Exception e) {
            System.err.println("=== LOGIN FALLIDO - Error inesperado ===");
            System.err.println("Tipo: " + e.getClass().getName());
            System.err.println("Mensaje: " + e.getMessage());
            e.printStackTrace();
            throw new UnauthorizedException("Error al iniciar sesión: " + e.getMessage());
        }
    }

    public Usuario obtenerUsuarioActual() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Usuario) {
            return (Usuario) authentication.getPrincipal();
        }
        throw new UnauthorizedException("Usuario no autenticado");
    }
}
