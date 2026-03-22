package com.zerowaiting.zwapi.store.manager.storeMgmt.dto;

import com.zerowaiting.zwapi.global.enums.StoreCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StoreMgmtInfoDto {
    private Long id;
    private String name;
    private String address;
    private String addressDetail;
    private String intro;
    private String explanation;
    private String phoneNumber;
    private StoreCategory category;
    private String note;
    private String closeDate;
    private Boolean isActive;
}
