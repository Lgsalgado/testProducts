package com.example.testback.unit;

import com.example.testback.infrastructure.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
    }

    @Test
    void generateToken_ShouldCreateValidToken() {
        // When
        String token = jwtUtil.generateToken("testuser");
        
        // Then
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void extractUsername_ShouldReturnCorrectUsername() {
        // Given
        String token = jwtUtil.generateToken("testuser");
        
        // When
        String username = jwtUtil.extractUsername(token);
        
        // Then
        assertEquals("testuser", username);
    }

    @Test
    void validateToken_ShouldReturnTrueForValidToken() {
        // Given
        String token = jwtUtil.generateToken("testuser");
        UserDetails userDetails = new User("testuser", "pass", new ArrayList<>());
        
        // When & Then
        assertTrue(jwtUtil.validateToken(token, userDetails));
    }

    @Test
    void validateToken_ShouldReturnFalseForInvalidUsername() {
        // Given
        String token = jwtUtil.generateToken("testuser");
        UserDetails userDetails = new User("otheruser", "pass", new ArrayList<>());
        
        // When & Then
        assertFalse(jwtUtil.validateToken(token, userDetails));
    }
}
