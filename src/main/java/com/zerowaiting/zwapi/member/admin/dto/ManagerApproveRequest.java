package com.zerowaiting.zwapi.member.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ManagerApproveRequest {
    private Long id;
    private String reason;
}
