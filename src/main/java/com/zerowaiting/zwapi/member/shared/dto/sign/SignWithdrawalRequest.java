package com.zerowaiting.zwapi.member.shared.dto.sign;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SignWithdrawalRequest {
    @NotNull(message = "비밀번호를 입력해주세요.")
    private String password;
}
