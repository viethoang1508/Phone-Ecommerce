package org.example.product_service_phone_ecommerce_.service;

import org.example.product_service_phone_ecommerce_.dto.FilterProducts;
import org.example.product_service_phone_ecommerce_.dto.ProductResponseDTO;
import org.example.product_service_phone_ecommerce_.dto.request.CreateProductRequest;
import org.example.product_service_phone_ecommerce_.dto.request.UpdateProductRequest;
import org.example.product_service_phone_ecommerce_.entity.Product;
import org.example.product_service_phone_ecommerce_.kafka.event.OrderCreatedEvent;

import java.util.List;

public interface ProductService {
    List<Product> getAllProducts();
    List<ProductResponseDTO> getProductsByIdsList(FilterProducts filterProducts);
    Product createProduct(CreateProductRequest request);
    Product getProductById(String id);
    Product updateProduct(String id, UpdateProductRequest request);
    List<Product> deleteProductById(List<String> productIds);

    void lockProductsForOrders(OrderCreatedEvent event);
}
