package com.zerowaiting.zwapi.member.admin.dto;

import com.zerowaiting.zwapi.global.enums.ManagerStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ManagerPending {
    private Long id;
    private String email;
    private String phoneNumber;
    private ManagerStatus status;
    private BusinessDeclarationWithImg businessDeclarationWithImg;
}
