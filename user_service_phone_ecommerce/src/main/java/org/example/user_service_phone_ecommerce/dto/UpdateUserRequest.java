package org.example.user_service_phone_ecommerce.dto;

import jakarta.persistence.Column;
import lombok.Data;

@Data
public class UpdateUserRequest {
    private String fullName;

    private String phone;

    private String address;
}
