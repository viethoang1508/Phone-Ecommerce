package org.example.order_service_phone_ecommerce.controller;

import lombok.RequiredArgsConstructor;
import org.example.order_service_phone_ecommerce.dto.BaseResponse;
import org.example.order_service_phone_ecommerce.dto.OrderResponseDTO;
import org.example.order_service_phone_ecommerce.dto.request.CreateOrderRequest;
import org.example.order_service_phone_ecommerce.entity.Order;
import org.example.order_service_phone_ecommerce.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/orders")
public class OrderController {
    private final OrderService orderService;
    @PostMapping("/create")
    public ResponseEntity<BaseResponse<Order>> createOrder(
            @RequestBody CreateOrderRequest request,
            JwtAuthenticationToken authentication
    ) {
        String userId = authentication.getToken().getSubject();
        request.setUserId(userId);
        return ResponseEntity.ok(new BaseResponse<>(orderService.createOrder(request), "Create order successfully"));
    }

    @GetMapping("/my-orders")
    public ResponseEntity<BaseResponse<List<OrderResponseDTO>>> getMyOrders(
            JwtAuthenticationToken authentication
    ){
        String userId = authentication.getToken().getSubject();
        return ResponseEntity.ok(new BaseResponse<>(orderService.getAllOrdersByUserId(userId), "Get all orders successfully"));
    }
}
