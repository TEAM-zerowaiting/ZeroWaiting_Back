package com.zerowaiting.zwapi.notification.user;

import com.zerowaiting.zwapi.notification.user.dto.Notification;
import com.zerowaiting.zwapi.notification.user.dto.NotificationAllResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;

import static com.zerowaiting.zwapi.global.util.identity.CheckRole.checkUser;
import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationService {
    private final NotificationRepository notificationRepository;

    public List<NotificationAllResponse> getMyAlarms() {
        checkUser();
        Long userId = getIdentityInfo().getId();

        try{
            return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)
                    .stream()
                    .map(noti -> {
                        NotificationAllResponse response = new NotificationAllResponse();
                        response.setAlarmId(noti.getId());
                        response.setTitle(noti.getTitle());

                        // 날짜 포맷팅 (yyyy-MM-dd)
                        if (noti.getCreatedAt() != null) {
                            response.setDate(noti.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                        }
                        return response;
                    })
                    .toList();
        } catch (Exception e) {
            throw new IllegalStateException("알림 불러오기에 실패하였습니다.");
        }

    }
}
