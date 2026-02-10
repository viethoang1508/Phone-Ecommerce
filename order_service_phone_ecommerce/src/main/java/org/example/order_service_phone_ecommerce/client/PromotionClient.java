package org.example.order_service_phone_ecommerce.client;

import org.example.order_service_phone_ecommerce.dto.FilterProducts;
import org.example.order_service_phone_ecommerce.dto.ProductResponseDTO;
import org.example.order_service_phone_ecommerce.dto.PromotionResponseDTO;

import java.util.List;

public interface PromotionClient {
    List<PromotionResponseDTO> getPromotionsByCodes(List<String> codes) ;
}
