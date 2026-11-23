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
public class TimeAttackMenuResponse {
    private List<TimeAttackMenuDto> menu;

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimeAttackMenuDto {
        private Long menuId;
        private String imgName;
        private String imgPath;
        private String dishCategory;
        private String classification;
        private String name;
        private Integer price;
        private Boolean signatureDish;
        private Boolean recommendedDish;
        private Boolean timeAttack;
        private Integer discountPercent;
        private Integer timeLimit;
    }
}
