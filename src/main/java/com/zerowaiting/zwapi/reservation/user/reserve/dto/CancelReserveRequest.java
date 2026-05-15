package com.zerowaiting.zwapi.reservation.user.reserve.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CancelReserveRequest {
    private List<Long> timeSlotIdList;
    private String cancelReason;
}
