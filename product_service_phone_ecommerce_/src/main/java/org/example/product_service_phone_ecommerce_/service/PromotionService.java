package org.example.product_service_phone_ecommerce_.service;

import org.example.product_service_phone_ecommerce_.dto.PromotionResponseDTO;
import org.example.product_service_phone_ecommerce_.dto.request.CreatePromotionRequest;
import org.example.product_service_phone_ecommerce_.entity.Product;
import org.example.product_service_phone_ecommerce_.entity.Promotion;

import java.util.List;

public interface PromotionService {
    Promotion createPromotionWithProducts (CreatePromotionRequest request);
    List<PromotionResponseDTO> getAllActivePromotions();
    List<PromotionResponseDTO> getPromotionsByCodes(List<String> promotionCodes);
    Integer deleteExpiredPromotions ();
}
