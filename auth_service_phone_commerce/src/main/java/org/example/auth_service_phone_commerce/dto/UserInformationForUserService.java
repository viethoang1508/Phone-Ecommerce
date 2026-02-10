package org.example.auth_service_phone_commerce.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserInformationForUserService {
    private String userId;
    private String username;
    private String email;
    // business info
    private String fullName;
    private String phone;
    private String address;
}
