package org.example.order_service_phone_ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.order_service_phone_ecommerce.entity.OrderItem;
import org.example.order_service_phone_ecommerce.entity.OrderStatus;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponseDTO {
    private String orderId;
    private String userId;
    private OrderStatus orderStatus;
    private Integer totalPrice;
    private Instant createdAt;

    private List<String> itemName;
}
