package com.zerowaiting.zwapi.global.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TableType {
    TABLE("TABLE", "테이블"),
    ROOM("ROOM", "룸"),
    WINDOW("WINDOW", "창가"),
    TOILET("TOILET", "화장실"),
    ENTRANCE("ENTRANCE", "입구");


    private final String code;
    private final String displayName;

    @JsonValue
    public String getCode() {
        return this.code;
    }
}
