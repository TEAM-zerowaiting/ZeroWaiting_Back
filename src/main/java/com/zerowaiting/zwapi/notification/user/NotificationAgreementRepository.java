package com.zerowaiting.zwapi.notification.user;

import com.zerowaiting.zwapi.member.user.shared.domain.User;
import com.zerowaiting.zwapi.notification.user.domain.UserNotificationAgreement;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface NotificationAgreementRepository extends JpaRepository<UserNotificationAgreement, Long> {
    @Query("SELECT u FROM UserNotificationAgreement u JOIN FETCH u.user WHERE u.user IN :userList")
    List<UserNotificationAgreement> findAllUser(@Param("userList") List<User> userList);
}
