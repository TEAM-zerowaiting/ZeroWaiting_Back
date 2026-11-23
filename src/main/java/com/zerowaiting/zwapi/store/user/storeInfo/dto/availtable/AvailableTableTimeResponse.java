package com.zerowaiting.zwapi.store.user.storeInfo.dto.availtable;

import com.zerowaiting.zwapi.store.manager.tableMgmt.dto.StoreFacilityDto;
import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AvailableTableTimeResponse {
    private List<AvailableTableTime> availableTableTime;
    private List<StoreFacilityDto> storeFacilityList;
}
