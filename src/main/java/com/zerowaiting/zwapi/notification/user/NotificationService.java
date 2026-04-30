package com.zerowaiting.zwapi.notification.user;

import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.global.util.identity.Identity;
import com.zerowaiting.zwapi.member.user.shared.domain.User;
import com.zerowaiting.zwapi.member.user.shared.infrasturctures.UserRepository;
import com.zerowaiting.zwapi.notification.user.domain.UserNotificationAgreement;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public void createNotificationAgreement(String fcmToken) {
        Identity identity = getIdentityInfo();
        User user = userRepository.findById(identity.getId()).orElseThrow(() -> new NotFoundException("유저가 존재하지 않습니다."));

        UserNotificationAgreement notificationAgreement = UserNotificationAgreement.builder()
                .user(user)
                .fcmToken(fcmToken)
                .build();

        notificationRepository.save(notificationAgreement);
    }
}
