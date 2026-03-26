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
    public Map<String, List<ReservationResponse>> getReservations(@PathVariable Long storeId) {
        List<ReservationResponse> list = reservationMgmtService.getReservationsForManager(storeId);

        //"reservationList"라는 Key에 붙여서 맵으로 반환
        Map<String, List<ReservationResponse>> responseMap = new HashMap<>();
        responseMap.put("reservations", list);

        return responseMap;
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
