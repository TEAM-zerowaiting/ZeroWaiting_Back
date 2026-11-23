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
public class OpeningHoursGetterResponse {
    private Long storeId;
    private String closeDate;
    private List<StoreOpeningHourDto> storeOpeningHourList;
}
