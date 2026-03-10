package com.zerowaiting.zwapi.member.shared.dto.sign;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SignWithdrawalRequest {
    private String password;
}
