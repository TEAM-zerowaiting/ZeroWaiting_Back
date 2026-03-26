package com.zerowaiting.zwapi.global.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum StoreCategoryEnum {
    KOREAN("KOREAN", "한식"),
    JAPANESE("JAPANESE", "일식"),
    CHINESE("CHINESE", "중식"),
    WESTERN("WESTERN", "양식"),
    ASIAN("ASIAN", "아시안푸드"),
    CAFE("CAFE", "카페"),
    BAKERY("BAKERY", "베이커리"),
    PUB_BAR("PUB_BAR", "펍 & 바");


    private final String code;
    private final String displayName;

    @JsonValue
    public String getCode() {
        return this.code;
    }
}
