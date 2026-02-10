package org.example.order_service_phone_ecommerce.client.impl;

import lombok.RequiredArgsConstructor;
import org.example.order_service_phone_ecommerce.client.ProductClient;
import org.example.order_service_phone_ecommerce.dto.BaseResponse;
import org.example.order_service_phone_ecommerce.dto.FilterProducts;
import org.example.order_service_phone_ecommerce.dto.ProductResponseDTO;
import org.example.order_service_phone_ecommerce.security.SecurityUtils;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ProductClientImpl implements ProductClient {
    private final WebClient.Builder webClientBuilder;

    @Override
    public List<ProductResponseDTO> search(FilterProducts filterProducts) {
        String token = SecurityUtils.getCurrentToken();
        BaseResponse<List<ProductResponseDTO>> response =
                webClientBuilder.build()
                        .post()
                        .uri("http://api-gateway:8282/products/search")
//                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .bodyValue(filterProducts)
                        .retrieve()
                        .bodyToMono(
                                new ParameterizedTypeReference<BaseResponse<List<ProductResponseDTO>>>(){}
                        )
                        .block();
        if (response == null || response.getData() == null) {
            throw new RuntimeException("Cannot get product list");
        }
        return response.getData();
    }
}
