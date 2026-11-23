package com.zerowaiting.zwapi.reservation.user.reserve;

import com.zerowaiting.zwapi.reservation.user.reserve.dto.CancelReserveRequest;
import com.zerowaiting.zwapi.reservation.user.reserve.dto.ReserveTryerRequest;
import com.zerowaiting.zwapi.reservation.user.reserve.dto.ReserveDetailResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservation")
@RequiredArgsConstructor
public class ReserveController {
    private final ReserveService reserveService;

    // 예약하기
    @PostMapping("/store")
    @ResponseStatus(HttpStatus.CREATED)
    public void reserveAndPay(@Valid @RequestBody ReserveTryerRequest request) {
        reserveService.reserveAndPay(request);
    }

    // 예약 취소하기
    @PatchMapping("/{reservationId}/cancellation")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelReservation(
            @PathVariable Long reservationId,
            @RequestBody CancelReserveRequest request) {
        reserveService.cancelReservation(reservationId, request);
    }

    // 방문 확정 알림 보내기
    // 스케줄러


    // 방문 확정
    @PatchMapping("/{reservationId}/payment-confirmation")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reservationConfirmed(
            @PathVariable Long reservationId) {
        reserveService.reservationConfirmed(reservationId);
    }

    // 이용 완료 알림 보내기
    // 스케줄러


    // 이용 완료 요청
    @PatchMapping("/{reservationId}/using-completion")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void usingComplete(
            @PathVariable Long reservationId) {
        reserveService.usingComplete(reservationId);
    }

    // 이용 완료 자동 변경
    // 스케줄러

    //주문 상세보기
    @GetMapping("/{reservationId}/detail")
    @ResponseStatus(HttpStatus.OK)
    public ReserveDetailResponse getReserveDetail(@PathVariable Long reservationId) {
        return reserveService.getReserveDetail(reservationId);
    }

    @DeleteMapping("/{reservationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReservationHistory(@PathVariable Long reservationId) {
        reserveService.deleteReservationHistory(reservationId);
    }
}
