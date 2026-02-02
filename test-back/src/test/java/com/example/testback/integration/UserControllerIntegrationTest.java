package com.example.testback.integration;

import com.example.testback.domain.model.User;
import com.example.testback.domain.port.in.UserUseCase;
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

import java.util.ArrayList;
import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserUseCase userUseCase;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    private String token;

    @BeforeEach
    void setUp() {
        UserDetails testUserDetails = new org.springframework.security.core.userdetails.User(
                "testuser", "password", new ArrayList<>()
        );
        when(customUserDetailsService.loadUserByUsername("testuser")).thenReturn(testUserDetails);
        token = "Bearer " + jwtUtil.generateToken("testuser");
    }

    @Test
    void getAllUsers_ShouldReturnList() throws Exception {
        User user = User.builder().id(1L).username("user1").build();
        when(userUseCase.getAllUsers()).thenReturn(Collections.singletonList(user));

        mockMvc.perform(get("/api/users")
                .header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("user1"));
    }

    @Test
    void getUserById_WhenExists_ShouldReturnUser() throws Exception {
        User user = User.builder().id(1L).username("user1").build();
        when(userUseCase.findUserById(1L)).thenReturn(Optional.of(user));

        mockMvc.perform(get("/api/users/1")
                .header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("user1"));
    }

    @Test
    void updateUser_ShouldReturnUpdatedUser() throws Exception {
        User input = User.builder().username("updated").build();
        User updated = User.builder().id(1L).username("updated").build();
        
        when(userUseCase.updateUser(eq(1L), any(User.class))).thenReturn(updated);

        mockMvc.perform(put("/api/users/1")
                .header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("updated"));
    }

    @Test
    void deleteUser_ShouldReturnNoContent() throws Exception {
        doNothing().when(userUseCase).deleteUser(1L);

        mockMvc.perform(delete("/api/users/1")
                .header("Authorization", token))
                .andExpect(status().isNoContent());
    }
}
