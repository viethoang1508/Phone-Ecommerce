package org.example.order_service_phone_ecommerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class OrderServicePhoneEcommerceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderServicePhoneEcommerceApplication.class, args);
    }

}
