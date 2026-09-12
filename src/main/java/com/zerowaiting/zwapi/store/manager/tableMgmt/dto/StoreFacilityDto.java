package com.zerowaiting.zwapi.store.manager.tableMgmt.dto;

import com.zerowaiting.zwapi.global.enums.TableType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StoreFacilityDto {
    @NotNull(message = "잘못된 입력입니다.")
    private Long facilityId;

    @NotNull(message = "좌표 입력은 필수입니다.")
    private Integer col;

    @NotNull(message = "좌표 입력은 필수입니다.")
    private Integer row;

    @NotNull(message = "테이블 타입 선택은 필수입니다.")
    private TableType type;
}
