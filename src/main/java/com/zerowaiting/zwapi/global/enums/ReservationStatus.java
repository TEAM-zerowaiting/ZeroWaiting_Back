package com.zerowaiting.zwapi.global.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ReservationStatus {
    PAYMENT_APPROVAL("PAYMENT_APPROVAL", "에약_승인_전"),
    APPROVED("APPROVED", "사장님_수락"),
    REJECTED("REJECTED", "사장님_거절"),
    CANCEL_REQUESTED("CANCEL_REQUESTED", "유저의_취소_요청"),
    PAYMENT_CONFIRMED("PAYMENT_CONFIRMED", "유저의_결제_확정"),
    UNAVAILABLE("UNAVAILABLE", "이용_불가"),
    USING_COMPLETED("USING_COMPLETED", "이용_완료");

    private final String code;
    private final String displayName;

    @JsonValue
    public String getCode() {
        return this.code;
    }
}
