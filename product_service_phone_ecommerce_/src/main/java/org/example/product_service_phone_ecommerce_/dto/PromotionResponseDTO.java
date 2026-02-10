package org.example.product_service_phone_ecommerce_.dto;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;
import org.example.product_service_phone_ecommerce_.entity.DiscountType;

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
