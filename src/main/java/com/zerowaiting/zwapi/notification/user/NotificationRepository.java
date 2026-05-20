package com.zerowaiting.zwapi.notification.user;

import com.zerowaiting.zwapi.notification.user.domain.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);

    //특정 알림 ID와 유저ID가 모두 일치하는 알림 1개 찾기
    Optional<Notification> findByIdAndUserId(Long id, Long userId);
}
