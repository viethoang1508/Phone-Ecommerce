package org.example.product_service_phone_ecommerce_.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Getter
@Setter
@Table(name = "products")
public class Product extends BaseEntity {
    @Id
    @GeneratedValue(generator = "uuid")
    @UuidGenerator
    private String id;

    private String name;

    @Column(name = "category_id")
    private String categoryId;

    private String description;

    private Integer price;

    private Integer stock;
}
