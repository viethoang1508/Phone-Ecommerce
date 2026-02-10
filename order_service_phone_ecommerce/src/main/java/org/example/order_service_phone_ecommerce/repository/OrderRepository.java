package org.example.order_service_phone_ecommerce.repository;

import org.example.order_service_phone_ecommerce.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order,String> {
    List<Order> findAllByCustomerIdAndIsDeletedFalse(String userId);
}
