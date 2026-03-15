package com.zerowaiting.zwapi.reservation.manager;

import com.zerowaiting.zwapi.reservation.manager.dto.ReservationResponse;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/store/{storeId}/reservation")
@RequiredArgsConstructor
public class ReservationMgmtController {
    private final ReservationMgmtService reservationMgmtService;

    @GetMapping("/manager")
    //사장님용 예약 목록 조회
    public ResponseEntity<List<ReservationResponse>> getReservations(@PathVariable Long storeId) {
        List<ReservationResponse> responses = reservationMgmtService.getReservationsForManager(storeId);
        return ResponseEntity.ok(responses);
    }
}
