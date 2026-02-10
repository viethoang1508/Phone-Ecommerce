package org.example.notification_service_phone_ecommerce.repository;

import org.example.notification_service_phone_ecommerce.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification,String> {
    // GLOBAL NOTI = noti ko có record trong notification recipients
    @Query("""
        SELECT n 
        from Notification n 
        where n.type in :types
        and n.isDeleted = false 
        and not exists (
            select r from NotificationRecipient r 
            where r.notificationId = n.id
        )
""")
    List<Notification> findAllByTypeInAndIsDeletedFalseAndIsDeleted(List<String> types);
}
