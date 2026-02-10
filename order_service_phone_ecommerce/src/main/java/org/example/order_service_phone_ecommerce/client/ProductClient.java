package org.example.order_service_phone_ecommerce.client;

import org.example.order_service_phone_ecommerce.dto.FilterProducts;
import org.example.order_service_phone_ecommerce.dto.ProductResponseDTO;

import java.util.List;

public interface ProductClient {
    List<ProductResponseDTO> search(FilterProducts filterProducts);
}
