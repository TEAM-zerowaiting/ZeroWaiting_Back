package com.zerowaiting.zwapi.store.manager.tableMgmt.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TableStatusUpdaterRequest {
    @NotNull(message = "잘못된 입력입니다.")
    private Long tableId;

    @NotNull(message = "테이블 번호 입력은 필수입니다.")
    private Long tableNumber;

    @NotNull(message = "테이블 활성화 여부는 필수입니다.")
    private Long isActive;
}
