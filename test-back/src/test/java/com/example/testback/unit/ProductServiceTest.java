package com.example.testback.unit;

import com.example.testback.application.service.ProductService;
import com.example.testback.domain.model.Product;
import com.example.testback.domain.port.out.ProductRepositoryPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepositoryPort productRepositoryPort;

    @InjectMocks
    private ProductService productService;

    @Test
    void createProduct_ShouldReturnSavedProduct() {
        // Given
        Product inputProduct = Product.builder().name("Laptop").price(BigDecimal.valueOf(1000)).stock(5).build();
        Product savedProduct = Product.builder().id(1L).name("Laptop").price(BigDecimal.valueOf(1000)).stock(5).build();

        when(productRepositoryPort.save(any(Product.class))).thenReturn(savedProduct);

        // When
        Product result = productService.createProduct(inputProduct);

        // Then
        assertNotNull(result.getId());
        assertEquals("Laptop", result.getName());
        verify(productRepositoryPort, times(1)).save(inputProduct);
    }

    @Test
    void getAllProducts_ShouldReturnList() {
        // Given
        Product p1 = Product.builder().id(1L).name("A").build();
        Product p2 = Product.builder().id(2L).name("B").build();
        when(productRepositoryPort.findAll()).thenReturn(Arrays.asList(p1, p2));

        // When
        List<Product> result = productService.getAllProducts();

        // Then
        assertEquals(2, result.size());
        verify(productRepositoryPort, times(1)).findAll();
    }

    @Test
    void getProductById_WhenExists_ShouldReturnProduct() {
        // Given
        Product p = Product.builder().id(1L).name("A").build();
        when(productRepositoryPort.findById(1L)).thenReturn(Optional.of(p));

        // When
        Optional<Product> result = productService.getProductById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
    }

    @Test
    void updateProduct_WhenExists_ShouldUpdate() {
        // Given
        Long id = 1L;
        Product existing = Product.builder().id(id).name("Old").build();
        Product updateInfo = Product.builder().name("New").build();
        Product updated = Product.builder().id(id).name("New").build();

        when(productRepositoryPort.findById(id)).thenReturn(Optional.of(existing));
        when(productRepositoryPort.save(any(Product.class))).thenReturn(updated);

        // When
        Product result = productService.updateProduct(id, updateInfo);

        // Then
        assertEquals("New", result.getName());
        verify(productRepositoryPort).save(updateInfo);
    }

    @Test
    void updateProduct_WhenNotExists_ShouldThrowException() {
        // Given
        Long id = 99L;
        Product updateInfo = Product.builder().name("New").build();
        when(productRepositoryPort.findById(id)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> productService.updateProduct(id, updateInfo));
    }
}
