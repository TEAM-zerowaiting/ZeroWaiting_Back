package com.zerowaiting.zwapi.store.manager.storeMgmt.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StorePaymentMethodDto {
    private Long paymentMethodId;
    private String paymentMethod;
}
