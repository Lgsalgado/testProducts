package com.example.testback.infrastructure.config;

import com.example.testback.domain.model.User;
import com.example.testback.domain.port.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserRepositoryPort userRepositoryPort;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            // Verificar si existe el usuario admin, si no, crearlo
            if (userRepositoryPort.findByUsername("admin").isEmpty()) {
                User admin = User.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("admin")) // Contraseña: admin
                        .email("admin@test.com")
                        .role("ADMIN")
                        .build();
                
                userRepositoryPort.save(admin);
                System.out.println(">>> Usuario por defecto creado: admin / admin");
            }
        };
    }
}
