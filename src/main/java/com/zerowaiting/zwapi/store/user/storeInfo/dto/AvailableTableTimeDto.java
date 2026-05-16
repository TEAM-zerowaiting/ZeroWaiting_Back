package com.zerowaiting.zwapi.store.user.storeInfo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AvailableTableTimeDto {
    private Long tableId;
    private Integer tableNumber;
    private String tableName;
    private CoordinatesDto coordinates;
    private Integer tableCapacity;
    private Boolean isActive;
    private List<AvailableTimeDto> availableTime;

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CoordinatesDto {
        private PointDto start;
        private PointDto end;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PointDto {
        private Integer x;
        private Integer y;
    }
}
