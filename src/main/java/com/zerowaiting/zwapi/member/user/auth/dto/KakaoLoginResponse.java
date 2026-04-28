package com.zerowaiting.zwapi.member.user.auth.dto;

import lombok.*;
import org.springframework.boot.hibernate.SpringJtaPlatform;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KakaoLoginResponse {
    private Long id;
    private String email;
    private String nickname;
    private String phoneNumber;
    private String accessToken;
    private String refreshToken;
}
