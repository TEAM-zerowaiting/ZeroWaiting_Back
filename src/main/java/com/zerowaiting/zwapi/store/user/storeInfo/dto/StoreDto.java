package com.zerowaiting.zwapi.store.user.storeInfo.dto;

import com.zerowaiting.zwapi.global.enums.StoreCategoryEnum;
import com.zerowaiting.zwapi.global.enums.StoreSubCategoryEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StoreDto {
    private Long storeId;
    private String name;
    private Boolean isTimeAttack;
    private Boolean isWished;
    private Integer wishCount;
    private Long wishId;
    private StoreCategoryEnum mainCategory;
    private StoreSubCategoryEnum subCategory;
    private String intro;
    private String discountEvent;
    private String address;
    private String addressDetail;
    private String phoneNumber;
    private List<OpeningTimeDto> openingTime;
    private List<String> amenities;
}
