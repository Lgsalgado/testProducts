package com.example.testback.unit;

import com.example.testback.domain.model.Product;
import com.example.testback.infrastructure.adapter.out.persistence.ProductPersistenceAdapter;
import com.example.testback.infrastructure.adapter.out.persistence.entity.ProductEntity;
import com.example.testback.infrastructure.adapter.out.persistence.repository.JpaProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductPersistenceAdapterTest {

    @Mock
    private JpaProductRepository jpaProductRepository;

    @InjectMocks
    private ProductPersistenceAdapter productPersistenceAdapter;

    @Test
    void save_ShouldMapDomainToEntityAndBack() {
        // Given
        Product domain = Product.builder().name("P1").price(BigDecimal.TEN).stock(5).build();
        ProductEntity entity = ProductEntity.builder().id(1L).name("P1").price(BigDecimal.TEN).stock(5).build();

        when(jpaProductRepository.save(any(ProductEntity.class))).thenReturn(entity);

        // When
        Product result = productPersistenceAdapter.save(domain);

        // Then
        assertEquals(1L, result.getId());
        assertEquals("P1", result.getName());
    }

    @Test
    void findById_ShouldMapEntityToDomain() {
        // Given
        ProductEntity entity = ProductEntity.builder().id(1L).name("P1").build();
        when(jpaProductRepository.findById(1L)).thenReturn(Optional.of(entity));

        // When
        Optional<Product> result = productPersistenceAdapter.findById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals("P1", result.get().getName());
    }
}
