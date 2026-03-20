package com.zerowaiting.zwapi.global.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RoleType {
    ROLE_USER("ROLE_USER", "일반 사용자"),
    ROLE_MANAGER("ROLE_MANAGER", "사장님"),
    ROLE_ADMIN("ROLE_ADMIN", "관리자");

    private final String code;
    private final String displayName;

    @JsonValue
    public String getCode() {
        return this.code;
    }
}
