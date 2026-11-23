package com.zerowaiting.zwapi.member.shared.dto.sign;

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
    private RoleType role;
    private String accessToken;
    private Long accessExpiration;
    private String refreshToken;
    private Long refreshExpiration;
}
