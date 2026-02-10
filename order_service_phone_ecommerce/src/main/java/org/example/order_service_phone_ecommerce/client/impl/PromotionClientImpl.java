package org.example.order_service_phone_ecommerce.client.impl;

import lombok.RequiredArgsConstructor;
import org.example.order_service_phone_ecommerce.client.PromotionClient;
import org.example.order_service_phone_ecommerce.dto.BaseResponse;
import org.example.order_service_phone_ecommerce.dto.ProductResponseDTO;
import org.example.order_service_phone_ecommerce.dto.PromotionResponseDTO;
import org.example.order_service_phone_ecommerce.security.SecurityUtils;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

@Component
@RequiredArgsConstructor
public class PromotionClientImpl implements PromotionClient {

    private final WebClient.Builder webClientBuilder;

    @Override
    public List<PromotionResponseDTO> getPromotionsByCodes(List<String> codes) {
        String token = SecurityUtils.getCurrentToken();

        BaseResponse<List<PromotionResponseDTO>> response =
                webClientBuilder.build()
                        .post()
                        .uri("http://product-service/promotion/search-by-codes")
//                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .bodyValue(codes)
                        .retrieve()
                        .bodyToMono(
                                new ParameterizedTypeReference<BaseResponse<List<PromotionResponseDTO>>>() {}
                        )
                        .block();

        if (response == null || response.getData() == null) {
            throw new RuntimeException("Cannot get promotion list from Product Service");
        }

        return response.getData();
    }
}

