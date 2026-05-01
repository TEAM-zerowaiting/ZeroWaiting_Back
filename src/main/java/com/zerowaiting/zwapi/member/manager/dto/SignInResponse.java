package com.zerowaiting.zwapi.member.manager.dto;

import com.zerowaiting.zwapi.global.enums.RoleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SignInResponse {
    private Long storeId;
    private RoleType role;
    private String accessToken;
    private Long accessExpiredAt;
    private String refreshToken;
    private Long refreshExpiredAt;
}
