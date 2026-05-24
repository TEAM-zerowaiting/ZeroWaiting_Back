package com.zerowaiting.zwapi.reservation.user.reserve.dto;

import com.zerowaiting.zwapi.global.scheduler.timeslot.TableTimeSlotId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CancelReserveRequest {
    private List<TableTimeSlotId> timeSlotIdList;
    private String cancelReason;
}
