package com.zerowaiting.zwapi.store.user.home.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class StoreByPriceResponseList {
    private List<StoreByPriceResponse> priceRangeStores;
}
