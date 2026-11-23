package com.zerowaiting.zwapi.global.email.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

public record CodeSenderDto(
        @NotNull(message = "이메일은 필수입력 사항입니다.")
        @Email(message = "올바른 형식이 아닙니다.")
        String email
) {
}
