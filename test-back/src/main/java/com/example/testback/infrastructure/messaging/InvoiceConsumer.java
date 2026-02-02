package com.example.testback.infrastructure.messaging;

import com.example.testback.domain.model.InvoiceEvent;
import com.example.testback.domain.port.in.ProductUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class InvoiceConsumer {

    private final ProductUseCase productUseCase;

    @RabbitListener(queues = "${app.rabbitmq.queue.invoice}")
    public void consumeInvoiceCreatedEvent(InvoiceEvent event) {
        log.info("Recibido evento InvoiceCreated para factura: {}", event.getInvoiceId());

        // 1. Simular envío de notificación
        sendNotification(event);

        // 2. Actualizar stock de productos
        updateStock(event);
    }

    private void sendNotification(InvoiceEvent event) {
        log.info("Enviando email a {} con el detalle de la factura...", event.getCustomerEmail());
        // Aquí iría la lógica real de envío de email
    }

    private void updateStock(InvoiceEvent event) {
        if (event.getItems() != null) {
            event.getItems().forEach(item -> {
                if (item.getProductId() == null) {
                    log.warn("Item de factura con productId nulo, saltando actualización de stock.");
                    return; // Saltar este item
                }

                log.info("Actualizando stock para producto ID: {}, cantidad vendida: {}", item.getProductId(), item.getQuantity());
                
                // Lógica real para descontar stock usando el caso de uso de productos
                productUseCase.getProductById(item.getProductId()).ifPresent(product -> {
                    int newStock = product.getStock() - item.getQuantity();
                    if (newStock < 0) {
                        log.warn("Stock insuficiente para producto ID: {}", product.getId());
                        // Aquí se podría manejar una excepción o lógica de compensación
                    } else {
                        product.setStock(newStock);
                        productUseCase.updateProduct(product.getId(), product);
                        log.info("Stock actualizado para producto {}. Nuevo stock: {}", product.getName(), newStock);
                    }
                });
            });
        }
    }
}
