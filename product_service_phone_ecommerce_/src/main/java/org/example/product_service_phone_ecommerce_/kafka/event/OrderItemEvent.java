package org.example.product_service_phone_ecommerce_.kafka.event;

import lombok.Data;

@Data
public class OrderItemEvent {
    private String productId;
    private Integer quantity;
}
