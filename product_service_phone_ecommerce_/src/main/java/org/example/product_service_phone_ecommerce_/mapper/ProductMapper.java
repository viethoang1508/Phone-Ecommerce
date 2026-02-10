package org.example.product_service_phone_ecommerce_.mapper;

import org.example.product_service_phone_ecommerce_.dto.request.CreateProductRequest;
import org.example.product_service_phone_ecommerce_.dto.request.UpdateProductRequest;
import org.example.product_service_phone_ecommerce_.entity.Product;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    Product fromProductCreateRequest (CreateProductRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    Product fromProductUpdateRequest (UpdateProductRequest request, @MappingTarget Product product);
}
