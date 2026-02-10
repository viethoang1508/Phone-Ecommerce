package org.example.order_service_phone_ecommerce.dto;

import lombok.Data;

@Data
public class ProductResponseDTO {
    private String id;

    private String name;

    private Integer price;

    private Integer stock;
}
