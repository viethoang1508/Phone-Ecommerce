package org.example.product_service_phone_ecommerce_.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Getter
@Setter
@Table(
        name = "product_promotion_mapping",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"product_id", "promotion_id"})
        }
)
public class ProductPromotionMapping extends BaseEntity {
    @Id
    @GeneratedValue(generator = "uuid")
    @UuidGenerator
    private String id;

    @Column(name = "product_id")
    private String productId;

    @Column(name = "promotion_id")
    private String promotionId;
}
