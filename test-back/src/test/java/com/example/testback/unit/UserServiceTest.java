package com.example.testback.unit;

import com.example.testback.application.service.UserService;
import com.example.testback.domain.model.User;
import com.example.testback.domain.port.out.UserRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void createUser_ShouldEncryptPasswordAndSave() {
        // Given
        User inputUser = User.builder().username("test").password("rawPass").build();
        User savedUser = User.builder().id(1L).username("test").password("encodedPass").build();

        when(passwordEncoder.encode("rawPass")).thenReturn("encodedPass");
        when(userRepositoryPort.save(any(User.class))).thenReturn(savedUser);

        // When
        User result = userService.createUser(inputUser);

        // Then
        assertEquals("encodedPass", result.getPassword());
        verify(passwordEncoder).encode("rawPass");
        verify(userRepositoryPort).save(inputUser);
    }

    @Test
    void findUserById_ShouldReturnUser() {
        // Given
        User user = User.builder().id(1L).username("test").build();
        when(userRepositoryPort.findById(1L)).thenReturn(Optional.of(user));

        // When
        Optional<User> result = userService.findUserById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals("test", result.get().getUsername());
    }

    @Test
    void getAllUsers_ShouldReturnList() {
        // Given
        User u1 = User.builder().username("u1").build();
        User u2 = User.builder().username("u2").build();
        when(userRepositoryPort.findAll()).thenReturn(Arrays.asList(u1, u2));

        // When
        List<User> result = userService.getAllUsers();

        // Then
        assertEquals(2, result.size());
    }

    @Test
    void updateUser_WhenExists_ShouldUpdate() {
        // Given
        Long id = 1L;
        User existing = User.builder().id(id).username("old").password("oldPass").build();
        User updateInfo = User.builder().username("new").password("newPass").build();
        User saved = User.builder().id(id).username("new").password("encodedNewPass").build();

        when(userRepositoryPort.findById(id)).thenReturn(Optional.of(existing));
        when(passwordEncoder.encode("newPass")).thenReturn("encodedNewPass");
        when(userRepositoryPort.save(any(User.class))).thenReturn(saved);

        // When
        User result = userService.updateUser(id, updateInfo);

        // Then
        assertEquals("new", result.getUsername());
        assertEquals("encodedNewPass", result.getPassword());
    }

    @Test
    void updateUser_WhenPasswordEmpty_ShouldKeepOldPassword() {
        // Given
        Long id = 1L;
        User existing = User.builder().id(id).username("old").password("oldPass").build();
        User updateInfo = User.builder().username("new").password("").build();
        User saved = User.builder().id(id).username("new").password("oldPass").build();

        when(userRepositoryPort.findById(id)).thenReturn(Optional.of(existing));
        when(userRepositoryPort.save(any(User.class))).thenReturn(saved);

        // When
        User result = userService.updateUser(id, updateInfo);

        // Then
        assertEquals("oldPass", result.getPassword());
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void deleteUser_ShouldCallRepository() {
        // When
        userService.deleteUser(1L);
        
        // Then
        verify(userRepositoryPort).deleteById(1L);
    }
}
