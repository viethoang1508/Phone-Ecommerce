package org.example.notification_service_phone_ecommerce.repository;

import org.example.notification_service_phone_ecommerce.entity.UserNotificationSetting;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserNotificationSettingRepo extends JpaRepository<UserNotificationSetting,String> {
}
