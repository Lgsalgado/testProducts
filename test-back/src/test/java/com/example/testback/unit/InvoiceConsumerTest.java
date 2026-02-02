package com.example.testback.unit;

import com.example.testback.domain.model.InvoiceEvent;
import com.example.testback.domain.model.Product;
import com.example.testback.domain.port.in.ProductUseCase;
import com.example.testback.infrastructure.messaging.InvoiceConsumer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InvoiceConsumerTest {

    @Mock
    private ProductUseCase productUseCase;

    @InjectMocks
    private InvoiceConsumer invoiceConsumer;

    @Test
    void consumeInvoiceCreatedEvent_ShouldUpdateStock() {
        // Given
        InvoiceEvent.InvoiceItem item = new InvoiceEvent.InvoiceItem(1L, 5);
        InvoiceEvent event = InvoiceEvent.builder()
                .invoiceId("inv-1")
                .customerEmail("test@test.com")
                .items(Collections.singletonList(item))
                .build();

        Product product = Product.builder().id(1L).name("P1").stock(10).build();

        when(productUseCase.getProductById(1L)).thenReturn(Optional.of(product));

        // When
        invoiceConsumer.consumeInvoiceCreatedEvent(event);

        // Then
        verify(productUseCase).getProductById(1L);
        verify(productUseCase).updateProduct(eq(1L), argThat(p -> p.getStock() == 5));
    }

    @Test
    void consumeInvoiceCreatedEvent_WhenStockInsufficient_ShouldNotUpdate() {
        // Given
        InvoiceEvent.InvoiceItem item = new InvoiceEvent.InvoiceItem(1L, 20);
        InvoiceEvent event = InvoiceEvent.builder().items(Collections.singletonList(item)).build();

        Product product = Product.builder().id(1L).stock(10).build();

        when(productUseCase.getProductById(1L)).thenReturn(Optional.of(product));

        // When
        invoiceConsumer.consumeInvoiceCreatedEvent(event);

        // Then
        verify(productUseCase).getProductById(1L);
        verify(productUseCase, never()).updateProduct(any(), any());
    }
}
