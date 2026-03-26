package com.zerowaiting.zwapi.reservation.manager.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class ReservationResponse {
    private Long reservationId;
    private UserDto user;
    private TableDto table;
    private List<MenuDto> menu;
    private PaymentDto payment;
    private InfoDto info;
}
