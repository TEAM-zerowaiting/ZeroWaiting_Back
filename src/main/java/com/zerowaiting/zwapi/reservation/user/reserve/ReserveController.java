package com.zerowaiting.zwapi.reservation.user.reserve;

import com.zerowaiting.zwapi.reservation.user.reserve.dto.ReserveDetailResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ReserveController {
    private final ReserveService reserveService;

    //주문 상세보기
    @GetMapping("/api/reservation/{reservationId}/detail")
    @ResponseStatus(HttpStatus.OK)
    public ReserveDetailResponse getReserveDetail(@PathVariable Long reservationId) {
        return reserveService.getReserveDetail(reservationId);
    }

    @DeleteMapping("/api/reservation/{reservationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReservationHistory(@PathVariable Long reservationId) {
        reserveService.deleteReservationHistory(reservationId);
    }
}
