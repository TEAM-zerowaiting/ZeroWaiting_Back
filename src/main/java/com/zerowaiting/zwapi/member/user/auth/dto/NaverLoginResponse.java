package com.zerowaiting.zwapi.member.user.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NaverLoginResponse implements OauthLoginResponse{
    private Long id;
    private String provider;
    private String accessToken;
    private Long accessExpiration;
    private String refreshToken;
    private Long refreshExpiration;
}
