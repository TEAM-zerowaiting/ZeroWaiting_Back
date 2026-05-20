package com.zerowaiting.zwapi.reservation.manager;

import com.zerowaiting.zwapi.reservation.manager.dto.ReservationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ReservationMgmtController {
    private final ReservationMgmtService reservationMgmtService;

    //예약 조회
    @GetMapping("/api/store/{storeId}/reservation/manager")
    @ResponseStatus(HttpStatus.OK)
    public List<ReservationResponse>getReservations(@PathVariable Long storeId) {
        return reservationMgmtService.getReservationsForManager(storeId);
    }

    //예약 승인
    @PatchMapping("/api/reservation/{reservationId}/approvement")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void approveReservation(@PathVariable Long reservationId){
        reservationMgmtService.approveReservation(reservationId);
    }

    //예약 거절
    @PatchMapping("/api/reservation/{reservationId}/rejection")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void rejectReservation(@PathVariable Long reservationId){
        reservationMgmtService.rejectReservation(reservationId, "가게 사정으로 인한 거절");
    }

    //IllegalStateException 에러 발생 시
    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST) // 400 Bad Request
    public Map<String, String> handleIllegalStateException(IllegalStateException e) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", e.getMessage());
        return errorResponse;
    }
}
