package com.zerowaiting.zwapi.notification.user;

import com.zerowaiting.zwapi.notification.user.domain.UserNotificationAgreement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<UserNotificationAgreement, Long> {
}
