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
    CANCEL_REQUESTED("CANCEL_REQUESTED", "유저의_취소_요청"), // 100% 환불
    PAYMENT_CONFIRMED("PAYMENT_CONFIRMED", "유저의_결제_확정"),
    UNAVAILABLE("UNAVAILABLE", "이용_불가"),
    USING_COMPLETED("USING_COMPLETED", "이용_완료"),
    SAME_DAY_CANCELLATION("SAME_DAY_CANCELLATION", "당일 취소"),
    ONE_HOUR_CANCELLATION("ONE_HOUR_CANCELLATION", "1시간 전 취소"),
    THIRTY_MINUTE_CANCELLATION("THIRTY_MINUTE_CANCELLATION", "30분 전 취소"),
    FIFTEEN_MINUTE_CANCELLATION("FIFTEEN_MINUTE_CANCELLATION", "15분 전 취소");

    private final String code;
    private final String displayName;

    @JsonValue
    public String getCode() {
        return this.code;
    }
}
