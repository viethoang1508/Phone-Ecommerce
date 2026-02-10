package org.example.notification_service_phone_ecommerce.service;

import org.example.notification_service_phone_ecommerce.dto.NotificationDto;
import org.example.notification_service_phone_ecommerce.entity.Notification;
import org.example.notification_service_phone_ecommerce.kafka.event.LockFailedEvent;
import org.example.notification_service_phone_ecommerce.kafka.event.LockedSuccessEvent;
import org.example.notification_service_phone_ecommerce.kafka.event.PromotionCreatedEvent;

import java.time.LocalDateTime;
import java.util.List;

public interface NotificationService {
    void handleOrderFailed(LockFailedEvent lockFailedEvent);

    void handleOrderSuccess(LockedSuccessEvent lockedSuccessEvent);

    Notification markAsRead(String notificationId, String userId);

    List<NotificationDto> getUnreadByUserId(String userId);

    List<NotificationDto> getAllNotisByUserId(String userId);

    void handlePromotionCreated(PromotionCreatedEvent promotionCreatedEvent);
}
