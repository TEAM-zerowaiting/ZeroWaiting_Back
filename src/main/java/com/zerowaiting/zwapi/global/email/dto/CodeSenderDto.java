package com.zerowaiting.zwapi.global.email.dto;

import jakarta.validation.constraints.NotNull;

public record CodeSenderDto(
        @NotNull(message = "이메일은 필수입력 사항입니다.") String email
) {
}
