package org.example.auth_service_phone_commerce.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {
    @Bean
    @LoadBalanced // Dùng eureka
    public WebClient.Builder webClientBuilder(){
        return WebClient.builder();
    }
}
