package com.zerowaiting.zwapi.member.user.zeropay.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AccountTransactionDto {
    private LocalDate date;
    private LocalTime time;
    private String description;
    private String displayName;
    private String counterparty;
    private Integer amount;
    private Integer balance;
    private String type;
    private String branch;
}
