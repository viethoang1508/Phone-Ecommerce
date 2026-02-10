package org.example.order_service_phone_ecommerce.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.order_service_phone_ecommerce.client.ProductClient;
import org.example.order_service_phone_ecommerce.client.PromotionClient;
import org.example.order_service_phone_ecommerce.dto.*;
import org.example.order_service_phone_ecommerce.dto.request.CreateOrderRequest;
import org.example.order_service_phone_ecommerce.dto.request.OrderItemRequest;
import org.example.order_service_phone_ecommerce.entity.Order;
import org.example.order_service_phone_ecommerce.entity.OrderItem;
import org.example.order_service_phone_ecommerce.entity.OrderStatus;
import org.example.order_service_phone_ecommerce.exception.ApplicationException;
import org.example.order_service_phone_ecommerce.kafka.event.LockFailedEvent;
import org.example.order_service_phone_ecommerce.kafka.event.LockedSuccessEvent;
import org.example.order_service_phone_ecommerce.kafka.event.OrderCreatedEvent;
import org.example.order_service_phone_ecommerce.kafka.event.OrderItemEvent;
import org.example.order_service_phone_ecommerce.repository.OrderItemRepository;
import org.example.order_service_phone_ecommerce.repository.OrderRepository;
import org.example.order_service_phone_ecommerce.service.OrderService;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor

public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PromotionClient  promotionClient;
    private final ProductClient productClient;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    @Transactional
    public Order createOrder(CreateOrderRequest request) {
        log.info(
                "Create order - START, userId={}, itemCount={}",
                request.getUserId(),
                request.getItems().size()
        );

        //Validate
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new ApplicationException("items is empty");
        }
        for (OrderItemRequest orderItemRequest : request.getItems()) {
            if (orderItemRequest.getProductId() == null || orderItemRequest.getProductId().isEmpty()) {
                throw new ApplicationException("productId is null");
            }
            if (orderItemRequest.getQuantity() == null || orderItemRequest.getQuantity() <= 0) {
                throw new ApplicationException("quantity must be greater than 0");
            }
        }

        // Gộp product
        Map<String, Integer> qtyByProduct = new HashMap<>();
        for (OrderItemRequest orderItemRequest : request.getItems()) {
            String productId = orderItemRequest.getProductId();
            Integer quantity = orderItemRequest.getQuantity();

            if (qtyByProduct.containsKey(productId)) {
                qtyByProduct.put(productId, qtyByProduct.get(productId) + quantity);
            }else{
                qtyByProduct.put(productId, quantity);
            }
        }

        log.debug("Merged product quantities: {}", qtyByProduct);

        FilterProducts filterProducts = new FilterProducts(new ArrayList<>(qtyByProduct.keySet()));

        // Gọi sang Product Service lấy thông tin sản phẩm
        List<ProductResponseDTO> products = productClient.search(filterProducts);

        log.info(
                "Fetched products from Product Service, requested={}, received={}",
                qtyByProduct.size(),
                products.size()
        );

        // Chuẩn hóa và gộp promotion code
        List<String> promotionCodes = normalizePromotionCodes(request.getPromotionCodes());

        log.info("Normalized promotion codes: {}", promotionCodes);

        // Lấy thông tin về promotion code
        List<PromotionResponseDTO> promotionInfo = List.of();
        if (!promotionCodes.isEmpty()) {
            promotionInfo = promotionClient.getPromotionsByCodes(promotionCodes);
        } else {
            log.info("No promotion code applied");
        }

        // Map productId với ProductResponseDTO
        Map<String, ProductResponseDTO> productMap = new HashMap<>();
        for (ProductResponseDTO product : products) {
            productMap.put(product.getId(), product);
        }

        Integer totalPrice = 0;
        List<OrderItem> orderItems = new ArrayList<>();

        for (String productId : qtyByProduct.keySet()) {
            Integer qty = qtyByProduct.get(productId);

            ProductResponseDTO product = productMap.get(productId);
            if (product == null) {
                throw new ApplicationException("Product is not found: " + productId);
            }

            if (qty > product.getStock()) {
                throw new ApplicationException("Not enough stock: " + productId);
            }

            Integer finalPrice = applyPromotions(productId, product.getPrice(), promotionInfo);

            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(productId);
            orderItem.setQuantity(qty);
            orderItem.setPrice(finalPrice);

            totalPrice = totalPrice + finalPrice * qty;

            orderItems.add(orderItem);
        }

        // Tạo đơn
        Order order = new Order();
        order.setCustomerId(request.getUserId());
        order.setStatus(OrderStatus.PENDING);
        order.setTotalAmount(totalPrice);

        order = orderRepository.save(order);

        log.info(
                "Order created successfully: OrderID={}, totalPrice={}",
                order.getId(),
                totalPrice
        );

        // Cập orderId cho OrderItems
        for (OrderItem orderItem : orderItems) {
            orderItem.setOrderId(order.getId());
        }
        orderItemRepository.saveAll(orderItems);

        // Publish event order-created
        List<OrderItemEvent> orderItemEvents = new ArrayList<>();
        for (OrderItem orderItem : orderItems) {
            OrderItemEvent orderItemEvent = new OrderItemEvent();
            orderItemEvent.setProductId(orderItem.getProductId());
            orderItemEvent.setQuantity(orderItem.getQuantity());

            orderItemEvents.add(orderItemEvent);
        }

        OrderCreatedEvent orderCreatedEvent = new OrderCreatedEvent();
        orderCreatedEvent.setOrderId(order.getId());
        orderCreatedEvent.setUserId(request.getUserId());
        orderCreatedEvent.setTotalPrice(totalPrice);
        orderCreatedEvent.setItems(orderItemEvents);

        log.info(
                "Publishing OrderCreatedEvent: orderId={}. itemCount={}",
                order.getId(),
                orderItemEvents.size()
        );

        kafkaTemplate.send("order-created", orderCreatedEvent);

        return order;
    }

    // Chuẩn hóa mã promotion
    private List<String> normalizePromotionCodes(List<String> promotionCodes) {
        if (promotionCodes == null || promotionCodes.isEmpty()) {
            return List.of();
        }

        return promotionCodes.stream()
                .filter(code -> code != null && !code.isBlank())
                .map(String::trim)
                .map(String::toUpperCase)
                .distinct()
                .toList();
    }

    // Tính giá ưu đãi
    private Integer applyPromotions (String productId, Integer originalUnitPrice, List<PromotionResponseDTO> promotions) {
        if (promotions == null || promotions.isEmpty()) {
            return originalUnitPrice;
        }

        Integer bestPrice = originalUnitPrice;
        for (PromotionResponseDTO promotion : promotions) {

            // Promotion không áp dụng cho product này thì bỏ qua
            if(promotion.getProductIds() == null ||
            !promotion.getProductIds().contains(productId)) {
                continue;
            }

            Integer discountedPrice = originalUnitPrice;

            // Tính giá sau khi giảm
            if (promotion.getDiscountType() == DiscountType.PERCENT) {
                Integer discountedAmount = originalUnitPrice * promotion.getDiscountValue()/100;
                discountedPrice = originalUnitPrice - discountedAmount;
            }

            if (promotion.getDiscountType() == DiscountType.FIXED) {
                discountedPrice = originalUnitPrice - promotion.getDiscountValue();
            }

            if (discountedPrice < 0) {
                discountedPrice = 0;
            }

            // Chọn giá thấp hơn
            if (discountedPrice < bestPrice) {
                bestPrice = discountedPrice;
            }
        }
        return bestPrice;
    }

    @Override
    @Transactional
    public void handleLockedSuccess(LockedSuccessEvent event) {
        String orderId = event.getOrderId();
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            log.error("Order id {} not found", orderId);
            return;
        }

        // Chỉ thực hiện nếu đơn hàng có status PENDING
        if (order.getStatus() != OrderStatus.PENDING) {
            log.warn("Ignore LockedSuccessEvent, invalid state. orderId={}, status={}",
                    orderId,
                    order.getStatus());
            return;
        }

        order.setStatus(OrderStatus.COMPLETED);
        orderRepository.save(order);

        log.info("Order completed: orderId = {}, totalAmount = {}", orderId, order.getTotalAmount());

        // Gửi kafka cho notification
        kafkaTemplate.send("notification-order-completed", event);
        log.info(
                "Publish notification-order-completed, orderId={}",
                orderId
        );
    }

    @Override
    @Transactional
    public void handleLockedFail(LockFailedEvent event) {
        String orderId = event.getOrderId();

        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            log.error("Order id {} not found", orderId);
            return;
        }

        // Chỉ thực hiện nếu đơn hàng có status PENDING
        if (order.getStatus() != OrderStatus.PENDING) {
            log.warn("Ignore LockFailedEvent, invalid state. orderId={}, status={}",
                    orderId,
                    order.getStatus());
            return;
        }

        order.setStatus(OrderStatus.CANCELED);
        orderRepository.save(order);

        log.warn("Order failed: orderId = {}", orderId);

        // Gửi kafka cho notification
        kafkaTemplate.send("notification-order-failed", event);
        log.info(
                "Publish notification-order-completed, orderId={}",
                orderId
        );
    }

    @Override
    public List<OrderResponseDTO> getAllOrdersByUserId(String userId) {
        if (userId == null || userId.isEmpty()) {
            throw new ApplicationException("userId is null or empty");
        }
        List<Order> orderList = orderRepository.findAllByCustomerIdAndIsDeletedFalse(userId);
        Map<String, Order> orderMap = orderList.stream().collect(Collectors.toMap(Order::getId, order -> order));

        List<String> orderIds = orderList.stream()
                .map(Order::getId)
                .toList();

        // Lấy dsach các order - item
        List<OrderItem> orderItemList = orderItemRepository.findAllByOrderIdInAndIsDeletedFalse(orderIds);

        // Danh sách các productIDs
        Set<String> productIds = new HashSet<>();

        // Mapping OrderId - Các mapping order - items
        Map<String, List<OrderItem>> mappingMap = new HashMap<>();
        for (OrderItem orderItem : orderItemList) {
            productIds.add(orderItem.getProductId());
            if(mappingMap.containsKey(orderItem.getOrderId())) {
                mappingMap.get(orderItem.getOrderId()).add(orderItem);
            }else  {
                List<OrderItem> list = new ArrayList<>();
                list.add(orderItem);
                mappingMap.put(orderItem.getOrderId(), list);
            }
        }

        FilterProducts filterProducts = new FilterProducts();
        filterProducts.setProductIds(productIds.stream().toList());
        // Mapping ProductId - ProductName
        List<ProductResponseDTO> products = productClient.search(filterProducts);
        Map<String, String> productMap = products.stream()
                .collect(Collectors.toMap(ProductResponseDTO::getId, product -> product.getName()));

        // List keets quả
        List<OrderResponseDTO> orderResponseDTOList = new ArrayList<>();
        for (String orderId : mappingMap.keySet()) {
            OrderResponseDTO orderResponseDTO = new OrderResponseDTO();
            orderResponseDTO.setOrderId(orderId);
            orderResponseDTO.setUserId(userId);
            orderResponseDTO.setOrderStatus(orderMap.get(orderId).getStatus());
            orderResponseDTO.setTotalPrice(orderMap.get(orderId).getTotalAmount());
            orderResponseDTO.setCreatedAt(orderMap.get(orderId).getCreatedDate());
            orderResponseDTO.setItemName(new ArrayList<>());

            // Với mỗi order item có trong mapping Order - Items với key là orderId hiện tại
            for (OrderItem orderItem : mappingMap.get(orderId)) {
                // Add tên sản phẩm vào itemName
                orderResponseDTO.getItemName().add(productMap.get(orderItem.getProductId()));
            }
            orderResponseDTOList.add(orderResponseDTO);
        }

        // Sắp xếp
        orderResponseDTOList.sort(
                Comparator.comparing(OrderResponseDTO::getCreatedAt).reversed()
        );
        return orderResponseDTOList;
    }
}
