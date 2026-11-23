package com.zerowaiting.zwapi.member.shared.dto.password;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CodeRequest {
    @NotNull(message = "이메일은 필수 입력 항목입니다.")
    @NotBlank(message = "이메일은 필수 입력 항목입니다.")
    @Email(message = "올바른 이메일 형식이 아닙니다.")
    private String email;

    @NotNull(message = "코드 입력은 필수 입력 항목입니다")
    @NotBlank(message = "코드 입력은 필수 입력 항목입니다.")
    @Size(min = 6, max = 6, message = "코드는 6자리 입니다.")
    private String code;
}
