package org.example.product_service_phone_ecommerce_.kafka.event;

import lombok.Data;

import java.util.List;

@Data
public class OrderCreatedEvent {
    private String orderId;

    private String userId;

    private Integer totalPrice;

    private List<OrderItemEvent> items;
}
