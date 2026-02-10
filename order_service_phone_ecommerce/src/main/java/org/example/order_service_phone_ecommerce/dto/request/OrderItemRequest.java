package org.example.order_service_phone_ecommerce.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
public class OrderItemRequest {
    @NotBlank
    private String productId;
    @Min(1)
    private Integer quantity;
}
