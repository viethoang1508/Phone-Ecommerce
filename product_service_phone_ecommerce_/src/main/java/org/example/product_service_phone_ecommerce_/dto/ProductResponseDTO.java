package org.example.product_service_phone_ecommerce_.dto;

import lombok.Data;

@Data
public class ProductResponseDTO {
    private String id;

    private String name;

    private Integer price;

    private Integer stock;
}
