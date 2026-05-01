package com.zerowaiting.zwapi.reservation.user.reserve;

import com.zerowaiting.zwapi.reservation.user.reserve.dto.ReserveTryerRequest;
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
    public void reserveAndPay(@RequestBody ReserveTryerRequest request) {
        reserveService.reserveAndPay(request);
    }

    // 예약 취소하기


    // 방문 확정 알림 보내기


    // 방문 확정


    // 이용 완료 알림 보내기


    // 이용 완료 요청


    // 이용 완료 자동 변경



}
