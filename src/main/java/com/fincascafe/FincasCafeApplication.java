package com.fincascafe;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class FincasCafeApplication {

    public static void main(String[] args) {
        SpringApplication.run(FincasCafeApplication.class, args);
        System.out.println("==============================================");
        System.out.println("Sistema de Gestión de Fincas de Café iniciado");
        System.out.println("API disponible en: http://localhost:8080");
        System.out.println("==============================================");
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
