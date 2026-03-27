package com.zerowaiting.zwapi.member.shared.dto.email;

import com.zerowaiting.zwapi.global.enums.RoleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmailFinderRequest {
    private RoleType role;

    @NotNull(message = "전화번호는 필수 입력 항목입니다.")
    @NotBlank(message = "전화번호는 필수 입력 항목입니다.")
    // 휴대폰(010) 및 일반 지역번호(02, 031 등) 모두 커버하며 하이픈(-)을 강제하는 정규식
    @Pattern(regexp = "^\\d{3}-\\d{4}-\\d{4}$",
            message = "전화번호 형식이 올바르지 않습니다. (예: 010-1234-5678)")
    private String phoneNumber;
}
