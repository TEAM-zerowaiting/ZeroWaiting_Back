package com.zerowaiting.zwapi.global.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PaymentStatus {
    REFUND_COMPLETED("REFUND_COMPLETED", "환불완료"),
    SETTLEMENT_WAITING("SETTLEMENT_WAITING", "정산대기"),
    SETTLEMENT_COMPLETED("SETTLEMENT_COMPLETED", "정산완료");

    private final String code;
    private final String displayName;

    @JsonValue
    public String getCode() {
        return this.code;
    }
}
