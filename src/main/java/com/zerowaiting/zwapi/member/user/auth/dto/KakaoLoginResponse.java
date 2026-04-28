package com.zerowaiting.zwapi.member.user.auth.dto;

import lombok.*;
import org.springframework.boot.hibernate.SpringJtaPlatform;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KakaoLoginResponse implements OauthLoginResponse {
    private String id;
    private String provider;
    private String accessToken;
    private String refreshToken;
}
