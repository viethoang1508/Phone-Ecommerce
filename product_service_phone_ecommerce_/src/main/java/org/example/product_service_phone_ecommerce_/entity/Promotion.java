package org.example.product_service_phone_ecommerce_.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;
import org.mapstruct.EnumMapping;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "promotions")
public class Promotion extends BaseEntity{
    @Id
    @GeneratedValue(generator = "uuid")
    @UuidGenerator
    private String id;

    private String title;

    private String code;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "discount_type")
    private DiscountType discountType;

    @Column(name = "discount_value")
    private Integer discountValue;

    @Column(name = "discount_start")
    private LocalDateTime discountStart;

    @Column(name = "discount_end")
    private LocalDateTime discountEnd;

}
