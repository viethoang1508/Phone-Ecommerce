package org.example.order_service_phone_ecommerce.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class CreateOrderRequest {
    private String userId;
    @NotEmpty
    private List<OrderItemRequest> items;

    private List<String> promotionCodes;
}
