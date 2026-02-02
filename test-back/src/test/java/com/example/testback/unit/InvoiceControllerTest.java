package com.example.testback.unit;

import com.example.testback.domain.model.InvoiceEvent;
import com.example.testback.infrastructure.adapter.in.web.InvoiceController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class InvoiceControllerTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private InvoiceController invoiceController;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(invoiceController, "exchange", "test-exchange");
        ReflectionTestUtils.setField(invoiceController, "routingKey", "test-routing-key");
    }

    @Test
    void createInvoice_ShouldPublishEventAndReturnOk() {
        // Given
        InvoiceEvent event = new InvoiceEvent();
        
        // When
        ResponseEntity<Map<String, String>> response = invoiceController.createInvoice(event);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(event.getInvoiceId());
        
        Map<String, String> body = response.getBody();
        assertNotNull(body);
        assertEquals("Invoice created and event published", body.get("message"));
        assertEquals(event.getInvoiceId(), body.get("invoiceId"));
        
        verify(rabbitTemplate).convertAndSend(eq("test-exchange"), eq("test-routing-key"), eq(event));
    }
}
