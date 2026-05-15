package com.zerowaiting.zwapi.global.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TransactionType {
    WITHDRAWAL("WITHDRAWAL", "출금"),
    DEPOSIT("DEPOSIT", "입금");

    private final String code;
    private final String displayName;

    @JsonValue
    public String getCode() {
        return this.code;
    }

}
