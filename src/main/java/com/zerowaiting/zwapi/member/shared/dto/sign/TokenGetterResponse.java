package com.zerowaiting.zwapi.member.shared.dto.sign;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.ZonedDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TokenGetterResponse {
    private String accessToken;
    private ZonedDateTime accessExpiredAt;
    private String refreshToken;
    private ZonedDateTime refreshExpiredAt;
}
