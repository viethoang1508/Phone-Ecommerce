package org.example.auth_service_phone_commerce.controller;

import lombok.RequiredArgsConstructor;
import org.example.auth_service_phone_commerce.dto.LoginRequest;
import org.example.auth_service_phone_commerce.dto.RegistrationRequest;
import org.example.auth_service_phone_commerce.dto.TokenResponse;
import org.example.auth_service_phone_commerce.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody RegistrationRequest user) {
        authService.createUser(user);
        return ResponseEntity.ok("Người dùng được tạo thành công");
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest dto) {
        return ResponseEntity.ok(authService.login(dto));
    }

}
