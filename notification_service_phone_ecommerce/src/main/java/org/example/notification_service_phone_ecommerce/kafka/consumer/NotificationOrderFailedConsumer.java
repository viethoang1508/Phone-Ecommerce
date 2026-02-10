package org.example.notification_service_phone_ecommerce.kafka.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.notification_service_phone_ecommerce.kafka.event.LockFailedEvent;
import org.example.notification_service_phone_ecommerce.service.NotificationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class NotificationOrderFailedConsumer {
    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "notification-order-failed")
    @RetryableTopic(
            attempts = "4",
            backoff = @Backoff(delay = 2000, multiplier = 2),
            exclude = {NullPointerException.class, IllegalArgumentException.class}
    )
    public void handleOrderFailed(String json) throws JsonProcessingException {
        LockFailedEvent event = objectMapper.readValue(json, LockFailedEvent.class);
        if (event.getOrderId() == null || event.getUserId() == null) {
            log.error("Invalid event: {}", json);
            return;
        }
        notificationService.handleOrderFailed(event);
    }
}
