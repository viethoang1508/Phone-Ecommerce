package org.example.product_service_phone_ecommerce_.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateProductRequest {
    @Size(max = 100, message = "Product name must not exceed 100 characters")
    private String name;

    private String categoryId;

    private String description;

    @Min(value = 0, message = "Price must be greater than or equal to 0")
    private Integer price;

    @Min(value = 0, message = "Stock must be greater than or equal to 0")
    private Integer stock;
}
