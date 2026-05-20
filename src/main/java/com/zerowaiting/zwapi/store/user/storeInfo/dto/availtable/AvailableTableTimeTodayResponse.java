package com.zerowaiting.zwapi.store.user.storeInfo.dto.availtable;

import com.zerowaiting.zwapi.store.user.storeInfo.dto.AvailableTableTimeDto;
import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AvailableTableTimeTodayResponse {
    private List<AvailableTableTimeToday> availableTableTimeToday;
}
