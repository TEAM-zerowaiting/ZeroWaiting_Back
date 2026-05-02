package com.zerowaiting.zwapi.reservation.user.myTable.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class MyTableDataResponse {
    private ProfileDto profile;
    private ReservationDto reservation;
    private List<ReserveMenuDto> menu;
}
