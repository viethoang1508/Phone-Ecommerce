package org.example.product_service_phone_ecommerce_.service;

import org.example.product_service_phone_ecommerce_.dto.request.CreateCatgoryRequest;
import org.example.product_service_phone_ecommerce_.entity.Category;

import java.util.List;

public interface CategoryService {
    Category createCategory(CreateCatgoryRequest request);
    List<Category> getAllCategories();
}
