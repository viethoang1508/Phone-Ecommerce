package org.example.user_service_phone_ecommerce.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.user_service_phone_ecommerce.dto.BaseResponse;
import org.example.user_service_phone_ecommerce.dto.UpdateUserRequest;
import org.example.user_service_phone_ecommerce.dto.UserInformationForUserService;
import org.example.user_service_phone_ecommerce.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import org.example.user_service_phone_ecommerce.entity.User;

@RestController
@RequestMapping("/user")
@Slf4j
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping("/create")
    public ResponseEntity<BaseResponse<User>> create(
            @RequestBody @Valid UserInformationForUserService information) {

        User user = userService.create(information);

        BaseResponse<User> response = new BaseResponse<>();
        response.setData(user);
        response.setMessage("Successfully created user");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<BaseResponse<User>> getMyInfo(
            JwtAuthenticationToken token
    ) {
        String userId = token.getToken().getSubject();
        return ResponseEntity.ok(
                new BaseResponse<>(userService.getUserById(userId),
                        "Get user information successfully")
        );
    }

    @PostMapping("/me/update")
    public ResponseEntity<BaseResponse<User>> updateMyInfo(
            JwtAuthenticationToken token,
            @RequestBody UpdateUserRequest request
    ) {
        String userId = token.getToken().getSubject();
        return ResponseEntity.ok(
                new BaseResponse<>(userService.updateUserById(userId, request),
                        "Update user information successfully")
        );
    }
}
