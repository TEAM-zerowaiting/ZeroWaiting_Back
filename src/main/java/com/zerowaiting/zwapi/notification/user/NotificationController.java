package com.zerowaiting.zwapi.notification.user;

import com.zerowaiting.zwapi.notification.user.dto.NotificationApprovementRequest;
import com.zerowaiting.zwapi.reservation.user.reserve.dto.ReserveTryerRequest;
import com.zerowaiting.zwapi.notification.user.dto.NotificationAllResponse;
import com.zerowaiting.zwapi.notification.user.dto.NotificationDetailResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    //알람 목록 불러오기
    @GetMapping("/alarms")
    @ResponseStatus(HttpStatus.OK)
    public List<NotificationAllResponse> getAlarms(){
        return notificationService.getMyAlarms();
    }

    //알림 상세보기
    @GetMapping("/alarm/{id}")
    @ResponseStatus(HttpStatus.OK)
    public List<NotificationDetailResponse> getAlarmDetail(@PathVariable("id") Long alarmId){
        return notificationService.getAlarmDetail(alarmId);
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleIllegalStateException(IllegalStateException e) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", e.getMessage());
        return errorResponse;
    }
}
