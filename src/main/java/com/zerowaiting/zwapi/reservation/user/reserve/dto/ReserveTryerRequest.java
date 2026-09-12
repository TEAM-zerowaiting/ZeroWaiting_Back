package com.zerowaiting.zwapi.reservation.user.reserve.dto;

import com.zerowaiting.zwapi.global.scheduler.timeslot.TableTimeSlotId;
import com.zerowaiting.zwapi.reservation.user.myTable.dto.ReserveMenuDto;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReserveTryerRequest {
    @NotNull(message = "가게 id 입력은 필수")
    private Long storeId;

    @NotNull(message = "예약하고 싶은 시간을 선택해주세요.")
    private TableTimeSlotId reservingTimeSlotId;

    @NotNull(message = "이용할 시간을 선택해주세요.")
    private Integer occupiedTime;

    @NotNull(message = "인원 수를 입력해주세요.")
    private Integer headCount;

    @NotEmpty(message = "메뉴 선택은 필수입니다.")
    private List<Long> reserveMenuIdList;
}
