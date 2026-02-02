package com.example.testback.integration;

import com.example.testback.domain.model.Product;
import com.example.testback.domain.port.in.ProductUseCase;
import com.example.testback.infrastructure.security.CustomUserDetailsService;
import com.example.testback.infrastructure.security.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.ArrayList;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test") // Usar H2
class ProductControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductUseCase productUseCase;

    @MockBean // Simular el servicio de detalles de usuario
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    private String token;

    @BeforeEach
    void setUp() {
        // 1. Crear un UserDetails falso para el mock
        UserDetails testUserDetails = new org.springframework.security.core.userdetails.User(
                "testuser", "password", new ArrayList<>()
        );

        // 2. Configurar el mock para que devuelva el usuario falso
        when(customUserDetailsService.loadUserByUsername("testuser")).thenReturn(testUserDetails);

        // 3. Generar un token para ese usuario
        token = "Bearer " + jwtUtil.generateToken("testuser");
    }

    @Test
    void getAllProducts_ShouldReturnList() throws Exception {
        Product p1 = Product.builder().id(1L).name("Test Product").price(BigDecimal.TEN).stock(10).build();
        when(productUseCase.getAllProducts()).thenReturn(Collections.singletonList(p1));

        mockMvc.perform(get("/api/products")
                .header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Test Product"));
    }

    @Test
    void createProduct_ShouldReturnCreated() throws Exception {
        Product input = Product.builder().name("New Product").price(BigDecimal.valueOf(20.0)).stock(5).build();
        Product saved = Product.builder().id(1L).name("New Product").price(BigDecimal.valueOf(20.0)).stock(5).build();

        when(productUseCase.createProduct(any(Product.class))).thenReturn(saved);

        mockMvc.perform(post("/api/products")
                .header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void getProducts_WithoutToken_ShouldReturnForbidden() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isForbidden());
    }
}
