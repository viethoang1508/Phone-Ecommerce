package org.example.product_service_phone_ecommerce_.mapper;

import org.example.product_service_phone_ecommerce_.dto.request.CreateCatgoryRequest;
import org.example.product_service_phone_ecommerce_.entity.Category;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CategoryMapper {
    Category fromCategoryCreateRequest (CreateCatgoryRequest request);
}
