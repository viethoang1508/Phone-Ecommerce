package org.example.notification_service_phone_ecommerce.repository;

import org.example.notification_service_phone_ecommerce.entity.NotificationRecipient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.swing.text.html.Option;
import java.util.List;
import java.util.Optional;

public interface NotificationRecipientRepo extends JpaRepository<NotificationRecipient,String> {
    Optional<NotificationRecipient> findByUserIdAndNotificationIdAndIsDeletedFalse(String userId, String notificationId);
    List<NotificationRecipient> findByUserIdAndIsDeletedFalse(String userId);
    @Query("""
    SELECT r
    FROM NotificationRecipient r
    WHERE r.readAt IS NULL
      AND r.userId = :userId
      AND r.isDeleted = false
""")
    List<NotificationRecipient> findUnreadByUserId(@Param("userId") String userId);

}
