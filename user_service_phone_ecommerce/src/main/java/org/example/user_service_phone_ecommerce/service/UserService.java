package org.example.user_service_phone_ecommerce.service;

import org.example.user_service_phone_ecommerce.dto.UpdateUserRequest;
import org.example.user_service_phone_ecommerce.dto.UserInformationForUserService;
import org.example.user_service_phone_ecommerce.entity.User;

public interface UserService {
    User create(UserInformationForUserService information);
    User getUserById(String id);
    User updateUserById(String id, UpdateUserRequest request);
}
