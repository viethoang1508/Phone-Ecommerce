package org.example.notification_service_phone_ecommerce.kafka.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.notification_service_phone_ecommerce.kafka.event.LockedSuccessEvent;
import org.example.notification_service_phone_ecommerce.kafka.event.PromotionCreatedEvent;
import org.example.notification_service_phone_ecommerce.service.NotificationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class PromotionCreatedConsumer {
    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "promotion_created")
    @RetryableTopic(
            attempts = "4",
            backoff = @Backoff(delay = 2000, multiplier = 2),
            exclude = {NullPointerException.class, IllegalArgumentException.class}
    )
    public void handlePromotionCreated(String json) throws JsonProcessingException {
        PromotionCreatedEvent event = objectMapper.readValue(json, PromotionCreatedEvent.class);
        if (event.getPromotionId() == null) {
            log.error("Invalid event: {}", json);
            return;
        }
        notificationService.handlePromotionCreated(event);
    }
}
