package com.zerowaiting.zwapi.member.user.zeropay.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChargingResponse {
    private String bankName;
    private String accountNumber;
}
