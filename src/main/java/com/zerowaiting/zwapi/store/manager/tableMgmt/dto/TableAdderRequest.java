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
public class TableAdderRequest {
    @NotNull(message = "테이블 번호 입력은 필수입니다.")
    private Long tableNumber;
    private String tableName;

    @NotNull(message = "좌표 입력은 필수입니다.")
    private Float startX;

    @NotNull(message = "좌표 입력은 필수입니다.")
    private Float startY;

    @NotNull(message = "좌표 입력은 필수입니다.")
    private Float endX;

    @NotNull(message = "좌표 입력은 필수입니다.")
    private Float endY;

    @NotNull(message = "테이블 수용인원 입력은 필수입니다.")
    private Integer tableCapacity;

    @NotNull(message = "테이블 활성화 여부는 필수입니다.")
    private Boolean isActive;
}
