package com.zerowaiting.zwapi.member.user.zeropay;

import com.zerowaiting.zwapi.member.user.zeropay.dto.AccountInfoResponse;
import com.zerowaiting.zwapi.member.user.zeropay.dto.ChargingResponse;
import com.zerowaiting.zwapi.member.user.zeropay.dto.TransListResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/zeropay")
@RequiredArgsConstructor
public class ZeropayController {
    private final ZeropayService zeropayService;
    @Value("${zerowaiting.bankname}")
    private String bankName;
    @Value("${zerowaiting.accountNumber}")
    private String accountNumber;

    @PostMapping("/account-info")
    @ResponseStatus(HttpStatus.OK)
    public AccountInfoResponse getAccountInfo() {
        return zeropayService.getAccountInfo();
    }

    @PostMapping("/charging")
    @ResponseStatus(HttpStatus.OK)
    public ChargingResponse chargeMoney() {
        return ChargingResponse.builder().bankName(bankName).accountNumber(accountNumber).build();
    }

    @GetMapping("/transaction-list")
    @ResponseStatus(HttpStatus.OK)
    public TransListResponse getTransactionList() {
        return zeropayService.getTransactionList();
    }

}
