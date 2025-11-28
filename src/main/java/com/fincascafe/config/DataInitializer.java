package com.fincascafe.config;

import com.fincascafe.model.Usuario;
import com.fincascafe.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Crear Admin si no existe
        if (!usuarioRepository.findByEmail("admin@sistema.com").isPresent()) {
            Usuario admin = new Usuario();
            admin.setNombreCompleto("Admin Sistema");
            admin.setEmail("admin@sistema.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setTelefono("3001234567");
            admin.setDireccion("Armenia");
            admin.setTipoUsuario(Usuario.TipoUsuario.ADMIN);
            admin.setActivo(true);
            usuarioRepository.save(admin);
            System.out.println("✓ Usuario ADMIN creado: admin@sistema.com");
        }

        // Crear Campesino si no existe
        if (!usuarioRepository.findByEmail("campesino@test.com").isPresent()) {
            Usuario campesino = new Usuario();
            campesino.setNombreCompleto("Juan Campesino");
            campesino.setEmail("campesino@test.com");
            campesino.setPassword(passwordEncoder.encode("campesino123"));
            campesino.setTelefono("3109876543");
            campesino.setDireccion("Calarcá");
            campesino.setTipoUsuario(Usuario.TipoUsuario.CAMPESINO);
            campesino.setActivo(true);
            usuarioRepository.save(campesino);
            System.out.println("✓ Usuario CAMPESINO creado: campesino@test.com");
        }

        // Crear Usuario Normal si no existe
        if (!usuarioRepository.findByEmail("test@mail.com").isPresent()) {
            Usuario normal = new Usuario();
            normal.setNombreCompleto("María Usuario");
            normal.setEmail("test@mail.com");
            normal.setPassword(passwordEncoder.encode("test123"));
            normal.setTelefono("3201234567");
            normal.setDireccion("Pereira");
            normal.setTipoUsuario(Usuario.TipoUsuario.NORMAL);
            normal.setActivo(true);
            usuarioRepository.save(normal);
            System.out.println("✓ Usuario NORMAL creado: test@mail.com");
        }

        System.out.println("=== Inicialización de datos completada ===");
    }
}
