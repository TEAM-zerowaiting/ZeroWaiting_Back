package com.zerowaiting.zwapi.notification.user.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NotificationDetailResponse {
    private Long alarmId;
    private String title;
    private String date;
    private String text;
    private String imgName;
    private String imgPath;
}
