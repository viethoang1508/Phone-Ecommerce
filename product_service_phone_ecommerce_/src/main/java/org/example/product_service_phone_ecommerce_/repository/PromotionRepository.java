package org.example.product_service_phone_ecommerce_.repository;

import org.example.product_service_phone_ecommerce_.entity.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface PromotionRepository extends JpaRepository<Promotion,String> {
// LẤY DỮ LIỆU
    Optional<Promotion> findByIdAndIsDeletedFalse(String id);
    @Query("""
        SELECT p
        FROM Promotion p
        WHERE p.isDeleted = false 
            and p.discountStart <= CURRENT_TIMESTAMP 
            and p.discountEnd >= CURRENT_TIMESTAMP 
    """)
    List<Promotion> getAllActivePromotions();

    @Query("""
    SELECT p
    FROM Promotion p
    WHERE p.code = :code
        AND p.isDeleted = false
        AND p.discountEnd >= CURRENT_TIMESTAMP
    """)
    Optional<Promotion> getByCode(String code);

    List<Promotion> findAllByCodeInAndIsDeletedFalse(List<String> codes);

    // SOFT DELETE
    @Modifying
    @Transactional
    @Query("""
        UPDATE Promotion p
        set p.isDeleted = true 
        where p.discountEnd >= CURRENT_TIMESTAMP 
        and p.isDeleted = false
    """)
    int deleteExpiredPromotions();
}
