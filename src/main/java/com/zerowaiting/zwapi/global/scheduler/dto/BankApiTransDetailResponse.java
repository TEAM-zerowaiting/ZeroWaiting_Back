package com.zerowaiting.zwapi.global.scheduler.dto;

import com.zerowaiting.zwapi.member.user.zeropay.dto.AccountTransactionDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BankApiTransDetailResponse {
    private Boolean success;
    private List<AccountTransactionDto> transactions;
    private AccountInfo accountInfo;
}
