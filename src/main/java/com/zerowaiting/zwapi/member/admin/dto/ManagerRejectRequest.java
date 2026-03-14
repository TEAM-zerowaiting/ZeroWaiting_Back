package com.zerowaiting.zwapi.member.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ManagerRejectRequest {
    private Long id;
    private String reason;
}
