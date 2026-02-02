package com.example.testback.infrastructure.adapter.in.web;

import com.example.testback.domain.model.InvoiceEvent;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
@Tag(name = "Invoice Management", description = "APIs for creating invoices and triggering events")
public class InvoiceController {

    private final RabbitTemplate rabbitTemplate;

    @Value("${app.rabbitmq.exchange.invoice}")
    private String exchange;

    @Value("${app.rabbitmq.routingkey.invoice}")
    private String routingKey;

    @PostMapping
    @Operation(summary = "Create an invoice and publish event")
    public ResponseEntity<Map<String, String>> createInvoice(@RequestBody InvoiceEvent invoiceEvent) {
        // Simular lógica de creación de factura (asignar ID, etc.)
        invoiceEvent.setInvoiceId(UUID.randomUUID().toString());

        // Publicar evento a RabbitMQ
        rabbitTemplate.convertAndSend(exchange, routingKey, invoiceEvent);

        // Crear respuesta JSON
        Map<String, String> response = new HashMap<>();
        response.put("message", "Invoice created and event published");
        response.put("invoiceId", invoiceEvent.getInvoiceId());

        return ResponseEntity.ok(response);
    }
}
