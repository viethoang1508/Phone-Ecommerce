package org.example.product_service_phone_ecommerce_.repository;

import org.example.product_service_phone_ecommerce_.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category,String> {
    Optional<Category> findByIdAndIsDeletedFalse(String id);
}
