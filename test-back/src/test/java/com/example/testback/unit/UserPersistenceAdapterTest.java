package com.example.testback.unit;

import com.example.testback.domain.model.User;
import com.example.testback.infrastructure.adapter.out.persistence.UserPersistenceAdapter;
import com.example.testback.infrastructure.adapter.out.persistence.entity.UserEntity;
import com.example.testback.infrastructure.adapter.out.persistence.repository.JpaUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserPersistenceAdapterTest {

    @Mock
    private JpaUserRepository jpaUserRepository;

    @InjectMocks
    private UserPersistenceAdapter userPersistenceAdapter;

    @Test
    void save_ShouldMapDomainToEntityAndBack() {
        // Given
        User domainUser = User.builder().username("test").email("test@test.com").build();
        UserEntity entity = UserEntity.builder().id(1L).username("test").email("test@test.com").build();

        when(jpaUserRepository.save(any(UserEntity.class))).thenReturn(entity);

        // When
        User result = userPersistenceAdapter.save(domainUser);

        // Then
        assertEquals(entity.getId(), result.getId());
        assertEquals(entity.getUsername(), result.getUsername());
    }

    @Test
    void findById_ShouldMapEntityToDomain() {
        // Given
        Long id = 1L;
        UserEntity entity = UserEntity.builder().id(id).username("test").build();
        when(jpaUserRepository.findById(id)).thenReturn(Optional.of(entity));

        // When
        Optional<User> result = userPersistenceAdapter.findById(id);

        // Then
        assertTrue(result.isPresent());
        assertEquals(id, result.get().getId());
        assertEquals("test", result.get().getUsername());
    }
}
