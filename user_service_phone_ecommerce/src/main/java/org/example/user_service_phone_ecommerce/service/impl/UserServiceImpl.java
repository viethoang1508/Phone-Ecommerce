package org.example.user_service_phone_ecommerce.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.user_service_phone_ecommerce.dto.UpdateUserRequest;
import org.example.user_service_phone_ecommerce.dto.UserInformationForUserService;
import org.example.user_service_phone_ecommerce.entity.User;
import org.example.user_service_phone_ecommerce.mapper.UserMapper;
import org.example.user_service_phone_ecommerce.repossitory.UserRepository;
import org.example.user_service_phone_ecommerce.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public User create(UserInformationForUserService information) {

        if (information.getUserId() == null) {
            throw new IllegalArgumentException("UserId (Keycloak) must not be null");
        }

        User user = userMapper.fromUserInformationForUserService(information);
        return userRepository.save(user);
    }

    @Override
    public User getUserById(String id) {
        User user = userRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(()->{throw new RuntimeException("User not found");});
        return user;
    }

    @Override
    @Transactional
    public User updateUserById(String id, UpdateUserRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Update request must not be null");
        }
        if (id.isEmpty()) {
            throw new IllegalArgumentException("User's id must not be empty");
        }
        User user = getUserById(id);
        userMapper.fromUpdateUserRequest(request, user);
        user = userRepository.save(user);
        return user;
    }
}
