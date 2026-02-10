package org.example.product_service_phone_ecommerce_;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
@SpringBootApplication
public class ProductServicePhoneEcommerceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductServicePhoneEcommerceApplication.class, args);
    }

}
