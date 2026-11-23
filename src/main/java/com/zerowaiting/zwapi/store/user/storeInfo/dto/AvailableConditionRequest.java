package com.zerowaiting.zwapi.store.user.storeInfo.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Data
public class AvailableConditionRequest {
    private String date;
    private String time;
    private Integer occupiedTime;
    private Integer headCount;
}
