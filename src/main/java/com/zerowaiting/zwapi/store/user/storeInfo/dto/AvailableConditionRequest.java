package com.zerowaiting.zwapi.store.user.storeInfo.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class AvailableConditionRequest {
    private String date;
    private String time;
    private Integer occupiedTime;
    private Integer headCount;
}
