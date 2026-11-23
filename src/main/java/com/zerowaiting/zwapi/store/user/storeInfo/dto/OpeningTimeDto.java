package com.zerowaiting.zwapi.store.user.storeInfo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OpeningTimeDto {
    private String day;
    private String openTime;
    private String closeTime;
    private String breakStartTime;
    private String breakEndTime;
    private String lastOrder;
}
