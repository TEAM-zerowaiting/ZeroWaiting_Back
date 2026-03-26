package com.zerowaiting.zwapi.reservation.manager.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InfoDto {
    private String dateTime;
    private Integer occupiedTime;
    private Integer headcount;
    private String status;
    private String statusReason;
}
