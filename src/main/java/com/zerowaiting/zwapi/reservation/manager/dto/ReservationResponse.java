package com.zerowaiting.zwapi.reservation.manager.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
@Builder
public class ReservationResponse {
    private Long reservationId;
    private UserDto user;
    private TableDto table;
    private List<MenuDto> menu;
    private PaymentDto payment;
    private InfoDto info;
}
