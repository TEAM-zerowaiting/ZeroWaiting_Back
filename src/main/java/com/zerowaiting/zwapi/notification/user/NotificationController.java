package com.zerowaiting.zwapi.notification.user;

import com.zerowaiting.zwapi.notification.user.dto.NotificationApprovementRequest;
import com.zerowaiting.zwapi.reservation.user.reserve.dto.ReserveTryerRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/notification")
public class NotificationController {
    private final NotificationService notificationService;
    // 내 활동에 대한 알림 -> redis
    // 공지사항 같은 알림
    @PostMapping("/approvement")
    @ResponseStatus(HttpStatus.CREATED)
    public void notificationApprovement(@RequestBody NotificationApprovementRequest request) {
        notificationService.createNotificationAgreement(request.getFcmToken());
    }
}
