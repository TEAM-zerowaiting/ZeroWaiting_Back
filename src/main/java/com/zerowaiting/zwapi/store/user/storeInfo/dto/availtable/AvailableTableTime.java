package com.zerowaiting.zwapi.store.user.storeInfo.dto.availtable;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AvailableTableTime {
    private Long tableId;
    private Integer tableNumber;
    private Integer row;
    private Integer col;
    private Integer tableCapacity;
    private Integer minimumOrderAmount;
    private Boolean canReserve;
    private List<TimeslotDto> timeslotDtoList;
}
