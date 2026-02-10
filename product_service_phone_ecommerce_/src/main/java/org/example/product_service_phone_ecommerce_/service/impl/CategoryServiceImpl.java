package org.example.product_service_phone_ecommerce_.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.product_service_phone_ecommerce_.dto.request.CreateCatgoryRequest;
import org.example.product_service_phone_ecommerce_.entity.Category;
import org.example.product_service_phone_ecommerce_.exception.ApplicationException;
import org.example.product_service_phone_ecommerce_.mapper.CategoryMapper;
import org.example.product_service_phone_ecommerce_.repository.CategoryRepository;
import org.example.product_service_phone_ecommerce_.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional
    public Category createCategory(CreateCatgoryRequest request) {
        log.info("Create Category - Start, name = {}", request.getName());
        if (request.getParentId() != null) {
            categoryRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ApplicationException("Parent Category Not Found"));
        }
        Category category = categoryMapper.fromCategoryCreateRequest(request);

        Category savedCategory = categoryRepository.save(category);

        log.info("Create Category - End, name = {}, id = {}", savedCategory.getName(), savedCategory.getId());
        return savedCategory;
    }

    @Override
    public List<Category> getAllCategories() {
        log.info("Get All Categories - Start");

        List<Category> allCategories = categoryRepository.findAll();

        log.info("Get All Categories - End");

        return allCategories;
    }
}
