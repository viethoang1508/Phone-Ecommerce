package org.example.notification_service_phone_ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification extends BaseEntity{

    @Id
    @GeneratedValue(generator = "uuid")
    @UuidGenerator
    private String id;

    @Column(nullable = false, length = 50)
    private String type;
    // ORDER_CREATED, ORDER_COMPLETED, PROMOTION, SYSTEM

    @Column(length = 255)
    private String title;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @Column(name = "source_service", nullable = false, length = 50)
    private String sourceService;
    // order-service, product-service, system

    @Column(name = "reference_id", length = 36)
    private String referenceId;
    // order_id / product_id / promotion_id

    @Column
    private Integer priority = 0;
    // 0: normal, 1: high, 2: urgent
}