package com.zerowaiting.zwapi.store.user.storeInfo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class StoreInfoHomeResponse {
    private List<String> thumbnails;
    private StoreDto storeInfo;
}
