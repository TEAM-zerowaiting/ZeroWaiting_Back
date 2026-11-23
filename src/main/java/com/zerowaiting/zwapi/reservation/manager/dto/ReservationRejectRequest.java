package com.zerowaiting.zwapi.reservation.manager.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class ReservationRejectRequest {
    @NotBlank(message = "거절 사유를 입력하세요.")
    private String reason;
}
