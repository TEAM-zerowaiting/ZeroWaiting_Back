package com.zerowaiting.zwapi.store.manager.openingTimeMgmt.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OpeningHourEditRequest {
    List<StoreOpeningHourDto> openingHoursDtoList;
}
