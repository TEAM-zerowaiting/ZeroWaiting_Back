package com.zerowaiting.zwapi.global.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BankCode {
    IBK("003", "기업은행"),
    KB("004", "국민은행"),
    HANA("005", "하나은행"),
    KB2("006", "국민은행"),
    SUHYUP("007", "수협은행"),
    NH("010", "NH농협은행"),
    NHAGRICULTURE("012", "농축협"),
    WOORI("020", "우리은행"),
    SHINHAN("021", "신한은행"),
    SC("023", "SC제일은행"),
    SUHYUP_CENTRAL("030", "수협중앙회"),
    IAM("031", "아이엠뱅크(구 대구은행)"),
    BUSAN("032", "부산은행"),
    GWANGJU("034", "광주은행"),
    JEJU("035", "제주은행"),
    JEONBUK("037", "전북은행"),
    KYUNGNAM("039", "경남은행"),
    SAEMAUL("045", "새마을금고"),
    SHINHYUP("047", "신협"),
    SAVINGS("050", "저축은행"),
    POST("071", "우체국"),
    KBANK("089", "케이뱅크"),
    KAKAO("090", "카카오뱅크"),
    TOSS("092", "토스뱅크");

    private final String code;
    private final String displayName;

    @JsonValue
    public String getCode() {
        return this.code;
    }
}