package org.example.product_service_phone_ecommerce_.repository;

import org.example.product_service_phone_ecommerce_.entity.ProductPromotionMapping;
import org.example.product_service_phone_ecommerce_.entity.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PromotionProductMappingRepository extends JpaRepository<ProductPromotionMapping, String> {
    List<ProductPromotionMapping> findByPromotionIdAndProductIdInAndIsDeletedFalse(
            String promotionId,
            List<String> productIds
        );

    List<ProductPromotionMapping> findAllByPromotionIdInAndIsDeletedFalse(List<String> ids);
}
