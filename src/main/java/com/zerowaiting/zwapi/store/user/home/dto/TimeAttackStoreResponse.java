package com.zerowaiting.zwapi.store.user.home.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimeAttackStoreResponse {
    private List<TimeAttackStoreDto> timeAttackStores;

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimeAttackStoreDto {
        private Long storeId;
        private String name;
        private Integer distance; // m 단위
        private String event;
        private String intro;
        private String imgName;
        private String imgPath;
    }
}
