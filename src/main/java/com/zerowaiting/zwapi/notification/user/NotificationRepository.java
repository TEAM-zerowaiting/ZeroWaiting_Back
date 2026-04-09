package com.zerowaiting.zwapi.notification.user;

import com.zerowaiting.zwapi.notification.user.dto.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);
}
