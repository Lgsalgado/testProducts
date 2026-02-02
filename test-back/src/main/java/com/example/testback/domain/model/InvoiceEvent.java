package com.example.testback.domain.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceEvent {
    
    private String invoiceId;
    
    @JsonAlias("customer") // Acepta "customer" o "customerEmail"
    private String customerEmail;
    
    @JsonAlias("total") // Acepta "total" o "totalAmount"
    private BigDecimal totalAmount;
    
    private List<InvoiceItem> items;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InvoiceItem {
        
        private Long productId;
        private Integer quantity;

        // Método especial para desempaquetar el objeto "product" que envía el front
        @JsonProperty("product")
        private void unpackProduct(Map<String, Object> product) {
            if (product != null && product.containsKey("id")) {
                this.productId = ((Number) product.get("id")).longValue();
            }
        }
    }
}
