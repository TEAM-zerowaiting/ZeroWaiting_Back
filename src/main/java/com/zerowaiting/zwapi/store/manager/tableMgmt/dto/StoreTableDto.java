package com.zerowaiting.zwapi.store.manager.tableMgmt.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StoreTableDto {
    @NotNull(message = "잘못된 입력입니다.")
    private Long tableId;

    @NotNull(message = "테이블 번호 입력은 필수입니다.")
    private Integer tableNumber;
    private String tableName;

    @NotNull(message = "좌표 입력은 필수입니다.")
    private Integer startX;

    @NotNull(message = "좌표 입력은 필수입니다.")
    private Integer startY;

    @NotNull(message = "좌표 입력은 필수입니다.")
    private Integer endX;

    @NotNull(message = "좌표 입력은 필수입니다.")
    private Integer endY;

    @NotNull(message = "테이블 수용인원 입력은 필수입니다.")
    private Integer tableCapacity;

    @NotNull(message = "테이블 활성화 여부는 필수입니다.")
    private Boolean isActive;
}
