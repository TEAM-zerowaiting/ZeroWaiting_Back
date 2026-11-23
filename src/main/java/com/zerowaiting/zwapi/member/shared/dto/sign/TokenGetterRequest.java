package com.zerowaiting.zwapi.member.shared.dto.sign;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TokenGetterRequest {
    @NotNull(message = "토큰을 입력해주세요.")
    private String refreshToken;
}
