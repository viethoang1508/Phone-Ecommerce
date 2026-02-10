package org.example.product_service_phone_ecommerce_.repository;

import org.example.product_service_phone_ecommerce_.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product,String> {
    // READ
    List<Product> findAllByIsDeletedFalse();
    Optional<Product> findByIdAndIsDeletedFalse(String id);
    List<Product> findAllByIdInAndIsDeletedFalse(List<String> ids);

    //SOFT DELETE
    @Modifying
    @Transactional
    @Query("""
        UPDATE Product p
        SET p.isDeleted = true
        WHERE p.id IN :ids
    """)
    int softDeleteByIds(List<String> ids);
}
