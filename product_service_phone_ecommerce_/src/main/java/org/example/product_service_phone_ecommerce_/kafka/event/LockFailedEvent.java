package org.example.product_service_phone_ecommerce_.kafka.event;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LockFailedEvent {
    private String orderId;
    private String userId;
    private String reason;
    private LocalDateTime failedAt;
}
