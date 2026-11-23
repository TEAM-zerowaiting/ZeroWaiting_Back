package com.zerowaiting.zwapi.member.user.agreement;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LocationAgreementRequest {
    private boolean status;
    private String timestamp;
}
