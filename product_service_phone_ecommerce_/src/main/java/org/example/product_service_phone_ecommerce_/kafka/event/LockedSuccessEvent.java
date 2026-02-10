package org.example.product_service_phone_ecommerce_.kafka.event;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
public class LockedSuccessEvent {
    private String orderId;
    private String userId;
    private Map<String, Integer> items;
    private LocalDateTime lockedAt;
}
