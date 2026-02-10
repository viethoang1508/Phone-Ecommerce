package org.example.product_service_phone_ecommerce_.dto.request;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.product_service_phone_ecommerce_.entity.DiscountType;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreatePromotionRequest {
    private String code;
    private String title;
    private String description;

    private DiscountType discountType;
    private Double discountValue;

    private LocalDateTime discountStart;
    private LocalDateTime discountEnd;

    // 👇 thêm để gán sản phẩm
    private List<String> productIds;
}
