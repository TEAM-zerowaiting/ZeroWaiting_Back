package com.zerowaiting.zwapi.store.manager.storeMgmt.dto;

import com.zerowaiting.zwapi.global.enums.StoreSubCategoryEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StoreSubCategoryDto {
    private Long subCategoryId;
    private StoreSubCategoryEnum subCategory;
}
