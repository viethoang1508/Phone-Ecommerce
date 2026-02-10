package org.example.product_service_phone_ecommerce_.kafka.consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.product_service_phone_ecommerce_.kafka.event.OrderCreatedEvent;
import org.example.product_service_phone_ecommerce_.service.ProductService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCreatedConsumer {
    private final ObjectMapper objectMapper;
    private final ProductService productService;

    @KafkaListener(topics = "order-created")
    @RetryableTopic(
            attempts = "4",
            backoff = @Backoff(delay = 2000, multiplier = 2),
            exclude = {NullPointerException.class, IllegalArgumentException.class}
    )
    public void handleOrderCreatedEvent(String json) throws JsonProcessingException {
        OrderCreatedEvent orderCreatedEvent = objectMapper.readValue(json, OrderCreatedEvent.class);

        if(orderCreatedEvent.getItems() == null || orderCreatedEvent.getItems().isEmpty()) {
            log.warn("No items in order created, orderId={}", orderCreatedEvent.getOrderId());
            return;
        }
        productService.lockProductsForOrders(orderCreatedEvent);
    }

}
