package org.example.product_service_phone_ecommerce_.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.product_service_phone_ecommerce_.dto.BaseResponse;
import org.example.product_service_phone_ecommerce_.dto.request.CreateCatgoryRequest;
import org.example.product_service_phone_ecommerce_.entity.Category;
import org.example.product_service_phone_ecommerce_.service.CategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;

    @GetMapping()
    public ResponseEntity<BaseResponse<List<Category>>> getAllCategories() {
        log.info("[GET] /categories - Success, total = {}", categoryService.getAllCategories().size());
        return ResponseEntity.ok(new BaseResponse<>(categoryService.getAllCategories(), "Get categories list successfully"));
    }

    @PostMapping("/create")
    public ResponseEntity<BaseResponse<Category>> createCategory(@RequestBody CreateCatgoryRequest request){
        Category category=categoryService.createCategory(request);
        log.info("[POST] /categories/create - Success, category = {}", category);
        return ResponseEntity.ok(new BaseResponse<>(category, "Create category successfully"));
    }
}
