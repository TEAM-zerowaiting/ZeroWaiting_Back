package com.zerowaiting.zwapi.store.manager.openingTimeMgmt.dto;

import com.zerowaiting.zwapi.store.manager.tableMgmt.dto.StoreTableDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OHTGetterResponse {
    private Long storeId;
    private String closeDate;
    private List<StoreTableDto> storeTableList;
    private List<StoreOpeningHourDto> storeOpeningHourList;
}
