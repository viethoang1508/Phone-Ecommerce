package org.example.product_service_phone_ecommerce_.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.product_service_phone_ecommerce_.dto.BaseResponse;
import org.example.product_service_phone_ecommerce_.dto.FilterProducts;
import org.example.product_service_phone_ecommerce_.dto.ProductResponseDTO;
import org.example.product_service_phone_ecommerce_.dto.request.CreateProductRequest;
import org.example.product_service_phone_ecommerce_.dto.request.UpdateProductRequest;
import org.example.product_service_phone_ecommerce_.entity.Product;
import org.example.product_service_phone_ecommerce_.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @PostMapping("/search")
    public ResponseEntity<BaseResponse<List<ProductResponseDTO>>> search(
            @RequestBody FilterProducts productFilter
    ) {

        List<ProductResponseDTO> products = productService.getProductsByIdsList(productFilter);
        log.info("[POST] /products/search - Search successfully, total={}", products.size());
        return ResponseEntity.ok(
                new BaseResponse<>(products, "Successfully searched")
        );
    }

    @GetMapping()
    public ResponseEntity<BaseResponse<List<Product>>> getAllProducts() {
        List<Product> products = productService.getAllProducts();
        return ResponseEntity.ok(
                new BaseResponse<>(products, "Successfully searched"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<Product>> getProductById(@PathVariable String id) {
        return ResponseEntity.ok(new BaseResponse<>(productService.getProductById(id), "Get product successfully" ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BaseResponse<Product>> updateProductById(@PathVariable String id,
                                                                   @RequestBody UpdateProductRequest request) {
        return ResponseEntity.ok(new BaseResponse<>(productService.updateProduct(id, request), "Update product successfully" ));
    }

    @PostMapping("/create")
    public ResponseEntity<BaseResponse<Product>> createProduct(@RequestBody CreateProductRequest request) {
        return ResponseEntity.ok(new BaseResponse<>(productService.createProduct(request), "Create product successfully"));
    }

    @DeleteMapping()
    public ResponseEntity<BaseResponse<List<Product>>> deleteProductById(@RequestBody List<String> ids) {
        return ResponseEntity.ok(
                new BaseResponse<>(productService.deleteProductById(ids), "Delete successfully")
        );
    }

}
