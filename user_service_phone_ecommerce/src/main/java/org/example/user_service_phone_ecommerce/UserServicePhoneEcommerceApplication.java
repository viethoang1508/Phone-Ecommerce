package org.example.user_service_phone_ecommerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableJpaAuditing
@SpringBootApplication
public class UserServicePhoneEcommerceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserServicePhoneEcommerceApplication.class, args);
    }

}
