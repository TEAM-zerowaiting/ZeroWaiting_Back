package com.zerowaiting.zwapi.store.user.storeInfo.dto.availtable;

import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AvailableTableTimeResponse {
    private List<AvailableTableTime> availableTableTime;
}
