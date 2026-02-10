package org.example.notification_service_phone_ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDto {

    private String id;
    private String title;
    private String content;
    private String type;
    private String status;
    private Instant sentAt;
    private LocalDateTime readAt;
}
