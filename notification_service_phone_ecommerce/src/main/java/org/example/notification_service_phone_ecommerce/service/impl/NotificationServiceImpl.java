package org.example.notification_service_phone_ecommerce.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.notification_service_phone_ecommerce.dto.NotificationDto;
import org.example.notification_service_phone_ecommerce.entity.Notification;
import org.example.notification_service_phone_ecommerce.entity.NotificationRecipient;
import org.example.notification_service_phone_ecommerce.entity.NotificationStatus;
import org.example.notification_service_phone_ecommerce.exception.ApplicationException;
import org.example.notification_service_phone_ecommerce.kafka.event.DiscountType;
import org.example.notification_service_phone_ecommerce.kafka.event.LockFailedEvent;
import org.example.notification_service_phone_ecommerce.kafka.event.LockedSuccessEvent;
import org.example.notification_service_phone_ecommerce.kafka.event.PromotionCreatedEvent;
import org.example.notification_service_phone_ecommerce.repository.NotificationRecipientRepo;
import org.example.notification_service_phone_ecommerce.repository.NotificationRepository;
import org.example.notification_service_phone_ecommerce.repository.UserNotificationSettingRepo;
import org.example.notification_service_phone_ecommerce.service.NotificationService;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@RequiredArgsConstructor
@Service
@Slf4j
public class NotificationServiceImpl implements NotificationService {
    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepo notificationRecipientRepo;
    private final UserNotificationSettingRepo userNotificationSettingRepo;

    private final ObjectMapper objectMapper;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    @Transactional
    public void handleOrderFailed(LockFailedEvent lockFailedEvent) {
        String orderId = lockFailedEvent.getOrderId();
        String userId = lockFailedEvent.getUserId();
        String reason = lockFailedEvent.getReason();
        LocalDateTime failedAt = lockFailedEvent.getFailedAt();

        Notification notification = new Notification();
        notification.setType("ORDER_FAILED");
        notification.setTitle("Order Failed");
        notification.setContent("Reason: " + reason);
        notification.setSourceService("order-service");
        notification.setReferenceId(orderId);
        notification.setPriority(2);

        notification = notificationRepository.save(notification);

        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setNotificationId(notification.getId());
        recipient.setUserId(userId);
        recipient.setStatus(NotificationStatus.SENT);
        recipient.setSentAt(LocalDateTime.now());

        recipient = notificationRecipientRepo.save(recipient);

    }

    @Override
    public void handleOrderSuccess(LockedSuccessEvent event) {
        String orderId = event.getOrderId();
        String userId = event.getUserId();

        // 1. Tạo Notification
        Notification notification = new Notification();
        notification.setType("ORDER_SUCCESS");
        notification.setTitle("Order Confirmed");
        notification.setContent(
                "Your order has been successfully created with "
                        + event.getItems().size() + " items."
        );
        notification.setSourceService("order-service");
        notification.setReferenceId(orderId);
        notification.setPriority(0); // normal

        notification = notificationRepository.save(notification);

        // 2. Gán notification cho user
        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setNotificationId(notification.getId());
        recipient.setUserId(userId);
        recipient.setStatus(NotificationStatus.SENT);
        recipient.setSentAt(LocalDateTime.now());

        notificationRecipientRepo.save(recipient);
    }

    @Override
    public Notification markAsRead(String notificationId, String userId) {
        NotificationRecipient recipient = notificationRecipientRepo
                .findByUserIdAndNotificationIdAndIsDeletedFalse(userId, notificationId)
                .orElseThrow(() -> new ApplicationException("Notification is not found"));

        if ("READ".equals(recipient.getStatus())) {
            return null;
        }

        recipient.setStatus(NotificationStatus.READ);
        recipient.setReadAt(LocalDateTime.now());

        notificationRecipientRepo.save(recipient);

        Notification notification = notificationRepository.findById(notificationId).orElseThrow(() -> new ApplicationException("Notification is not found"));

        return notification;
    }

    @Override
    public List<NotificationDto> getAllNotisByUserId(String userId) {

        // Personal Notifications
        List<NotificationRecipient> recipients =
                notificationRecipientRepo.findByUserIdAndIsDeletedFalse(userId);

        List<String> types = List.of("PROMOTION", "SYSTEM");
        List<Notification> globalNotis = notificationRepository.findAllByTypeInAndIsDeletedFalseAndIsDeleted(types);

        List<NotificationDto> result = new ArrayList<>();

        for (NotificationRecipient recipient : recipients) {

            Notification notification = notificationRepository
                    .findById(recipient.getNotificationId())
                    .orElseThrow(() -> new ApplicationException("Notification not found"));

            NotificationDto dto = new NotificationDto();
            dto.setId(notification.getId());
            dto.setTitle(notification.getTitle());
            dto.setContent(notification.getContent());
            dto.setType(notification.getType());
            dto.setStatus(recipient.getStatus().name());
            dto.setSentAt(recipient.getCreatedDate());
            dto.setReadAt(recipient.getReadAt());

            result.add(dto);
        }

        // Global Notifications
        for (Notification globalNoti : globalNotis) {
            NotificationDto dto = new NotificationDto();
            dto.setId(globalNoti.getId());
            dto.setTitle(globalNoti.getTitle());
            dto.setContent(globalNoti.getContent());
            dto.setType(globalNoti.getType());
            dto.setSentAt(globalNoti.getCreatedDate());
            result.add(dto);
        }

        result.sort(
                Comparator.comparing(
                        NotificationDto::getSentAt,
                        Comparator.nullsLast(Comparator.naturalOrder())
                )
        );
        return result;
    }

    @Override
    public List<NotificationDto> getUnreadByUserId(String userId) {
        List<NotificationRecipient> recipients =
                notificationRecipientRepo.findUnreadByUserId(userId);

        List<NotificationDto> result = new ArrayList<>();

        for (NotificationRecipient recipient : recipients) {

            Notification notification = notificationRepository
                    .findById(recipient.getNotificationId())
                    .orElseThrow(() -> new ApplicationException("Notification not found"));

            NotificationDto dto = new NotificationDto();
            dto.setId(notification.getId());
            dto.setTitle(notification.getTitle());
            dto.setContent(notification.getContent());
            dto.setType(notification.getType());
            dto.setStatus(recipient.getStatus().name());
            dto.setSentAt(recipient.getCreatedDate());
            dto.setReadAt(null);

            result.add(dto);
        }

        return result;
    }

    @Override
    @Transactional
    public void handlePromotionCreated(PromotionCreatedEvent event) {

        log.info(
                "Handle PromotionCreatedEvent, promotionId={}, code={}",
                event.getPromotionId(),
                event.getCode()
        );

        String content = String.format(
                "New promotion %s: %s %s applied to %d products",
                event.getCode(),
                event.getDiscountValue(),
                event.getDiscountType().equals("PERCENT") ? "%" : "VND",
                event.getProductIds() != null ? event.getProductIds().size() : 0
        );

        // Create GLOBAL notification
        Notification notification = new Notification();
        notification.setType("PROMOTION");
        notification.setTitle("New Promotion Available");
        notification.setContent(content);
        notification.setSourceService("product-service");
        notification.setReferenceId(event.getPromotionId());
        notification.setPriority(0);

        notificationRepository.save(notification);

        log.info(
                "Promotion notification created successfully, notificationId={}",
                notification.getId()
        );
    }

}
