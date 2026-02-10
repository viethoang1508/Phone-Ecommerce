package org.example.user_service_phone_ecommerce.dto;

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
