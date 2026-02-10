package org.example.auth_service_phone_commerce.client.impl;

import lombok.RequiredArgsConstructor;
import org.example.auth_service_phone_commerce.client.UserClient;
import org.example.auth_service_phone_commerce.dto.UserInformationForUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@RequiredArgsConstructor
public class UserClientImpl implements UserClient {
    private final WebClient.Builder webClientBuilder;

    @Override
    public void createUserInUserService(UserInformationForUserService information) {
        webClientBuilder.build()
                .post()
                .uri("http://USER-SERVICE/user/create")
                .bodyValue(information)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }
}
