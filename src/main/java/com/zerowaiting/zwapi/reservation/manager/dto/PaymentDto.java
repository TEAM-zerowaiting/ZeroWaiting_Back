package com.zerowaiting.zwapi.reservation.manager.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentDto {
    private Long paymentId;
    private Integer amountPaid;
    private String status;
}
