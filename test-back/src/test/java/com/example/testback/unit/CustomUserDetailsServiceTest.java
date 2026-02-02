package com.example.testback.unit;

import com.example.testback.domain.model.User;
import com.example.testback.domain.port.out.UserRepositoryPort;
import com.example.testback.infrastructure.security.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void loadUserByUsername_WhenUserExists_ShouldReturnUserDetails() {
        // Given
        User user = User.builder().username("test").password("pass").build();
        when(userRepositoryPort.findByUsername("test")).thenReturn(Optional.of(user));

        // When
        UserDetails result = customUserDetailsService.loadUserByUsername("test");

        // Then
        assertEquals("test", result.getUsername());
        assertEquals("pass", result.getPassword());
    }

    @Test
    void loadUserByUsername_WhenUserNotExists_ShouldThrowException() {
        // Given
        when(userRepositoryPort.findByUsername("unknown")).thenReturn(Optional.empty());

        // When & Then
        assertThrows(UsernameNotFoundException.class, () -> customUserDetailsService.loadUserByUsername("unknown"));
    }
}
