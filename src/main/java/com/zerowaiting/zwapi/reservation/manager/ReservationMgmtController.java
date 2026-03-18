package com.zerowaiting.zwapi.reservation.manager;

import com.zerowaiting.zwapi.reservation.manager.dto.ReservationRejectRequest;
import com.zerowaiting.zwapi.reservation.manager.dto.ReservationResponse;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ReservationMgmtController {
    private final ReservationMgmtService reservationMgmtService;

    //사장님용 예약 목록 조회
    @GetMapping("/api/store/{storeId}/reservation/manager")
    public ResponseEntity<List<ReservationResponse>> getReservations(@PathVariable Long storeId) {
        List<ReservationResponse> responses = reservationMgmtService.getReservationsForManager(storeId);
        return ResponseEntity.ok(responses);
    }

    //예약 승인
    @PatchMapping("/api/reservation/{reservationId}/approvement")
    public ResponseEntity<String> approveReservation(@PathVariable Long reservationId){
        reservationMgmtService.approveReservation(reservationId);
        return ResponseEntity.ok("예약이 성공적으로 승인되었습니다.");
    }

    //예약 거절
    @PatchMapping("/api/reservation/{reservationId}/rejection")
    public ResponseEntity<String> rejectReservation(@PathVariable Long reservationId, @RequestBody ReservationRejectRequest request){
        reservationMgmtService.rejectReservation(reservationId, request.getReason());
        return ResponseEntity.ok("예약이 거절되었습니다.");
    }
}
