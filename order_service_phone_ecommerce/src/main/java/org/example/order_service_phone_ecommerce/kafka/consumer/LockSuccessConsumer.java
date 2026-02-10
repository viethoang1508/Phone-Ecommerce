package org.example.order_service_phone_ecommerce.kafka.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.order_service_phone_ecommerce.kafka.event.LockFailedEvent;
import org.example.order_service_phone_ecommerce.kafka.event.LockedSuccessEvent;
import org.example.order_service_phone_ecommerce.service.OrderService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class LockSuccessConsumer {
    private final OrderService orderService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "product-lock-success")
    @RetryableTopic(
            attempts = "4",
            backoff = @Backoff(delay = 2000, multiplier = 2),
            exclude = {NullPointerException.class, IllegalArgumentException.class}
    )
    public void handleLockedSuccess(String json) throws JsonProcessingException {
        LockedSuccessEvent event = objectMapper.readValue(json, LockedSuccessEvent.class);
        if (event.getOrderId() == null || event.getOrderId().equals("")) {
            log.error("Order Id is null or empty");
            return;
        }
        orderService.handleLockedSuccess(event);
    }
}
