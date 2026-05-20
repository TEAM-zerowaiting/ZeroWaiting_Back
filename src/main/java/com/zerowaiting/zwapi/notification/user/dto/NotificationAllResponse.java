package com.zerowaiting.zwapi.notification.user.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NotificationAllResponse {
    private Long alarmId;
    private String title;
    private String date;
}
