package com.zerowaiting.zwapi.store.manager.openingTimeMgmt.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Time;
import java.time.DayOfWeek;
import java.time.LocalTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StoreOpeningHourDto {
    @NotNull(message = "잘못된 입력입니다.")
    private Long storeOpeningHoursId;

    @NotNull(message = "요일 선택은 필수입니다.")
    private DayOfWeek dayOfWeek;

    @NotNull(message = "해당 요일의 오픈 여부 필수입니다.")
    private Boolean isClose;

    @NotNull(message = "오픈시간 선택은 필수입니다.")
    private LocalTime openTime;

    @NotNull(message = "마감시간 선택은 필수입니다.")
    private LocalTime closeTime;

    @NotNull(message = "브레이크 시작 시간 선택은 필수입니다.")
    private LocalTime breakStart;

    @NotNull(message = "브레이크 마감 시간 선택은 필수입니다.")
    private LocalTime breakEnd;

    @NotNull(message = "라스트오더 시간 선택은 필수입니다.")
    private LocalTime lastOrderTime;
}
