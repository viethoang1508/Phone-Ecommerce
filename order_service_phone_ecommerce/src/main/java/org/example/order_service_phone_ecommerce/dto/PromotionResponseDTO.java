package org.example.order_service_phone_ecommerce.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class PromotionResponseDTO {
    private String id;

    private String title;

    private String code;

    private String description;

    private DiscountType discountType;

    private Integer discountValue;

    private LocalDateTime discountStart;

    private LocalDateTime discountEnd;

    private List<String> productIds;
}
