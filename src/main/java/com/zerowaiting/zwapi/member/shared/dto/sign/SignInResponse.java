package com.zerowaiting.zwapi.member.shared.dto.sign;

import com.zerowaiting.zwapi.global.enums.RoleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.ZonedDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SignInResponse {
    private RoleType role;
    private String accessToken;
    private ZonedDateTime accessExpiration;
    private String refreshToken;
    private ZonedDateTime refreshExpiration;
}
