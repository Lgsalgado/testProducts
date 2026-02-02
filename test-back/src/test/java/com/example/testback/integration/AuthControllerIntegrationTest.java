package com.example.testback.integration;

import com.example.testback.domain.model.User;
import com.example.testback.infrastructure.adapter.in.web.AuthController;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test") // Usar application-test.properties
@Transactional // Revertir cambios en la BD después de cada test
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void registerAndLogin_ShouldSucceed() throws Exception {
        // 1. Registrar un nuevo usuario
        User newUser = User.builder()
                .username("integration_test_user")
                .password("password123")
                .email("integration@test.com")
                .role("USER")
                .build();

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newUser)))
                .andExpect(status().isCreated());

        // 2. Intentar loguearse con las credenciales recién creadas
        AuthController.AuthRequest authRequest = new AuthController.AuthRequest();
        authRequest.setUsername("integration_test_user");
        authRequest.setPassword("password123");

        MvcResult result = mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isOk())
                .andExpect(content().string(notNullValue()))
                .andReturn();

        // Opcional: verificar que el token es válido (aunque JwtUtil ya lo hace)
        String token = result.getResponse().getContentAsString();
        System.out.println("Generated Token: " + token);
    }

    @Test
    void login_WithWrongCredentials_ShouldFail() throws Exception {
        AuthController.AuthRequest authRequest = new AuthController.AuthRequest();
        authRequest.setUsername("non_existent_user");
        authRequest.setPassword("wrong_password");

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isForbidden()); // Spring Security devuelve 403 por defecto en fallo de autenticación
    }
}
