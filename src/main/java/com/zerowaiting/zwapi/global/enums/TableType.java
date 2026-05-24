package com.zerowaiting.zwapi.global.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TableType {
    KOREAN("TABLE", "테이블"),
    JAPANESE("ROOM", "룸"),
    CHINESE("WINDOW", "창가"),
    WESTERN("TOILET", "화장실"),
    ASIAN("ENTRANCE", "입구");


    private final String code;
    private final String displayName;

    @JsonValue
    public String getCode() {
        return this.code;
    }
}
