package com.zerowaiting.zwapi.member.shared.dto.sign;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TokenGetterResponse {
    private String accessToken;
    private Long accessExpiredAt;
    private String refreshToken;
    private Long refreshExpiredAt;
}
