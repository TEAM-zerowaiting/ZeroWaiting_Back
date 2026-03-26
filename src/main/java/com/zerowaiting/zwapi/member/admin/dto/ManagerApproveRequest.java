package com.zerowaiting.zwapi.member.admin.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Value;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ManagerApproveRequest {
    @NotNull(message = "잘못된 입력입니다.")
    private Long id;
    @NotNull(message = "사유를 입력해주세요.")
    private String reason;
}
