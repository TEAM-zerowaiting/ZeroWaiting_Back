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
public class StoreTableDto {
    @NotNull(message = "잘못된 입력입니다.")
    private Long tableId;

    @NotNull(message = "테이블 번호 입력은 필수입니다.")
    private Integer tableNumber;

    private String tableName;

    @NotNull(message = "좌표 입력은 필수입니다.")
    private Integer col;

    @NotNull(message = "좌표 입력은 필수입니다.")
    private Integer row;

    private Integer minimumOrderAmount;

    @NotNull(message = "테이블 수용인원 입력은 필수입니다.")
    private Integer tableCapacity;

    @NotNull(message = "테이블 상태 설정은 필수입니다.")
    private Boolean isActive;

    @NotNull(message = "테이블 타입 선택은 필수입니다.")
    private TableType type;

}
