package org.example.notification_service_phone_ecommerce.controller;

import lombok.RequiredArgsConstructor;
import org.example.notification_service_phone_ecommerce.dto.BaseResponse;
import org.example.notification_service_phone_ecommerce.dto.NotificationDto;
import org.example.notification_service_phone_ecommerce.entity.BaseEntity;
import org.example.notification_service_phone_ecommerce.entity.Notification;
import org.example.notification_service_phone_ecommerce.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/notifications")
public class NotificationController {
    private final NotificationService notificationService;

    @PutMapping("/{notiId}/read")
    public ResponseEntity<BaseResponse<Notification>> markAsRead(@PathVariable String notiId,
                                                                 JwtAuthenticationToken authentication
    ) {
        String userId = authentication.getToken().getSubject();
        return ResponseEntity.ok(new BaseResponse<>(notificationService.markAsRead(notiId, userId), "Mark as Read"));
    }

    @GetMapping
    public ResponseEntity<BaseResponse<List<NotificationDto>>> getAllMyNotifications(JwtAuthenticationToken authentication) {
        String userId = authentication.getToken().getSubject();
        return ResponseEntity.ok(
                new BaseResponse<>(
                        notificationService.getAllNotisByUserId(userId),
                        "Get successfully"
                )
        );
    }

    @GetMapping("/unread")
    public ResponseEntity<BaseResponse<List<NotificationDto>>> getUnreadMyNotifications(JwtAuthenticationToken authentication) {
        String userId = authentication.getToken().getSubject();
        return ResponseEntity.ok(new BaseResponse<>(notificationService.getUnreadByUserId(userId), "Get successfully"));
    }

}
