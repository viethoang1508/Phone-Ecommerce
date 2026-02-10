package org.example.notification_service_phone_ecommerce.kafka.event;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class LockFailedEvent {
    private String orderId;
    private String userId;
    private String reason;
    private LocalDateTime failedAt;
}
