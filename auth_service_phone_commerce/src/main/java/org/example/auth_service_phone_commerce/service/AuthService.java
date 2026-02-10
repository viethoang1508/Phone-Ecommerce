package org.example.auth_service_phone_commerce.service;

import org.example.auth_service_phone_commerce.dto.LoginRequest;
import org.example.auth_service_phone_commerce.dto.RegistrationRequest;
import org.example.auth_service_phone_commerce.dto.TokenResponse;
import org.springframework.web.bind.annotation.RequestBody;

public interface AuthService {
    String createUser (RegistrationRequest request);
    TokenResponse login (LoginRequest loginRequest);
}
