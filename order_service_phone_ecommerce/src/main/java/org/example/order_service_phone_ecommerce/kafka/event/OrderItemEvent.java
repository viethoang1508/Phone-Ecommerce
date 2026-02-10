package org.example.order_service_phone_ecommerce.kafka.event;

import lombok.Data;

@Data
public class OrderItemEvent {
    private String productId;
    private Integer quantity;
}
