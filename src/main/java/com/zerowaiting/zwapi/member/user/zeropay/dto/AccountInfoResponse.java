package com.zerowaiting.zwapi.member.user.zeropay.dto;

import com.zerowaiting.zwapi.global.enums.BankCode;
import com.zerowaiting.zwapi.global.scheduler.dto.AccountInfo;
import jakarta.persistence.Column;
import lombok.*;
import lombok.experimental.SuperBuilder;

@EqualsAndHashCode(callSuper = true)
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class AccountInfoResponse extends AccountInfo {
    private BankCode bankCode;
    private String accountHolderName;
}
