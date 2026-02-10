package org.example.product_service_phone_ecommerce_.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.product_service_phone_ecommerce_.entity.DiscountType;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PromotionCreatedEvent {
    private String promotionId;
    private String code;
    private DiscountType discountType;
    private Double discountValue;
    private List<String> productIds;
}
