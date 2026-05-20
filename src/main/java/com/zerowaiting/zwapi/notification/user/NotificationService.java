package com.zerowaiting.zwapi.notification.user;

import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.global.util.identity.Identity;
import com.zerowaiting.zwapi.member.user.shared.domain.User;
import com.zerowaiting.zwapi.member.user.shared.infrasturctures.UserRepository;
import com.zerowaiting.zwapi.notification.user.domain.UserNotificationAgreement;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.zerowaiting.zwapi.notification.user.dto.Notification;
import com.zerowaiting.zwapi.notification.user.dto.NotificationAllResponse;
import com.zerowaiting.zwapi.notification.user.dto.NotificationDetailResponse;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;

import static com.zerowaiting.zwapi.global.util.identity.CheckRole.checkUser;
import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@Service
@RequiredArgsConstructor
// public class NotificationService {
//     private final NotificationRepository notificationRepository;
//     private final UserRepository userRepository;

//     public void createNotificationAgreement(String fcmToken) {
//         Identity identity = getIdentityInfo();
//         User user = userRepository.findById(identity.getId()).orElseThrow(() -> new NotFoundException("유저가 존재하지 않습니다."));

//         UserNotificationAgreement notificationAgreement = UserNotificationAgreement.builder()
//                 .user(user)
//                 .fcmToken(fcmToken)
//                 .build();

//         notificationRepository.save(notificationAgreement);
@Transactional(readOnly = true)
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final ModelMapper modelMapper;

    public List<NotificationAllResponse> getMyAlarms() {
        checkUser();
        Long userId = getIdentityInfo().getId();

        try {
            return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)
                    .stream()
                    .map(noti -> {
                        // 1. ModelMapper로 이름이 같은 필드(title) 자동 매핑!
                        NotificationAllResponse response = modelMapper.map(noti, NotificationAllResponse.class);
                        // 2. 이름이 다르거나 타입 변환이 필요한 필드 수동 세팅 (id -> alarmId, createdAt -> date)
                        response.setAlarmId(noti.getId());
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

    public List<NotificationDetailResponse> getAlarmDetail(Long alarmId) {
        checkUser();
        Long userId = getIdentityInfo().getId();

        try{
            NotificationDetailResponse response = notificationRepository.findByIdAndUserId(alarmId, userId)
                    .map(noti -> {
                        // 1. ModelMapper로 이름이 같은 필드들(title, text, imgName, imgPath) 자동 매핑
                        NotificationDetailResponse dto = modelMapper.map(noti, NotificationDetailResponse.class);

                        // 2. 이름이 다르거나 타입이 다른 필드만 수동으로 세팅 (id -> alarmId, createdAt -> date)
                        dto.setAlarmId(noti.getId());

                        if (noti.getCreatedAt() != null) {
                            dto.setDate(noti.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                        }
                        return dto;
                    })
                    .orElseThrow(() -> new IllegalStateException("알림 상세보기에 실패하였습니다."));
            return List.of(response);
        } catch (Exception e) {
            throw new IllegalStateException("알림 상세보기에 실패하였습니다.");
        }
    }
}
