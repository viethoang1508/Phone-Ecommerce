package org.example.order_service_phone_ecommerce.service;

import org.example.order_service_phone_ecommerce.dto.OrderResponseDTO;
import org.example.order_service_phone_ecommerce.dto.request.CreateOrderRequest;
import org.example.order_service_phone_ecommerce.entity.Order;
import org.example.order_service_phone_ecommerce.kafka.event.LockFailedEvent;
import org.example.order_service_phone_ecommerce.kafka.event.LockedSuccessEvent;

import java.util.List;

public interface OrderService {
    Order createOrder(CreateOrderRequest request);
    void handleLockedSuccess(LockedSuccessEvent event);
    void handleLockedFail(LockFailedEvent event);
    List<OrderResponseDTO> getAllOrdersByUserId(String userId);
}
