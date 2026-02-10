package org.example.product_service_phone_ecommerce_.mapper;

import org.example.product_service_phone_ecommerce_.dto.request.CreatePromotionRequest;
import org.example.product_service_phone_ecommerce_.entity.Promotion;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PromotionMapper {
    Promotion fromCreatePromotionRequest (CreatePromotionRequest request);
}
