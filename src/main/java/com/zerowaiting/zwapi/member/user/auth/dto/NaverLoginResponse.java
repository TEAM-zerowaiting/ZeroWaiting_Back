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
    private String id;
    private String provider;
    private String accessToken;
    private String refreshToken;
}
