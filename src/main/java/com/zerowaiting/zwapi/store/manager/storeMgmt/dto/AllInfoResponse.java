package com.zerowaiting.zwapi.store.manager.storeMgmt.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AllInfoResponse {
    private StoreMgmtInfoResponse storeMgmtInfoResponse;
    private List<StoreThumbnailDto> thumbnails;
    private List<StorePaymentMethodDto> paymentMethods;
    private List<StoreAmenityDto> amenities;
    private List<StoreDiscountEventDto> discountEvents;
}
