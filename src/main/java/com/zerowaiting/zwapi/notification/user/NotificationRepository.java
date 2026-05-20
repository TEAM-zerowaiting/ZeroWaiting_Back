package com.zerowaiting.zwapi.notification.user;

import com.zerowaiting.zwapi.member.user.shared.domain.User;
import com.zerowaiting.zwapi.notification.user.domain.UserNotificationAgreement;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

// public interface NotificationRepository extends JpaRepository<UserNotificationAgreement, Long> {
//     @Query("SELECT u FROM UserNotificationAgreement u JOIN FETCH u.user WHERE u.user IN :userList")
//     List<UserNotificationAgreement> findAllUser(@Param("userList") List<User> userList);
// }
import com.zerowaiting.zwapi.notification.user.dto.Notification;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);

    //특정 알림 ID와 유저ID가 모두 일치하는 알림 1개 찾기
    Optional<Notification> findByIdAndUserId(Long id, Long userId);
}
