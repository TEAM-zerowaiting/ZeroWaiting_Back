package com.zerowaiting.zwapi.reservation.user.paymentList;


import com.zerowaiting.zwapi.reservation.user.paymentList.dto.PaymentListResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class PaymentListController {
    private final PaymentListService paymentListService;

    //결제 내역 불러오기
    @GetMapping("/api/payment/list")
    @ResponseStatus(HttpStatus.OK)
    public PaymentListResponse getPaymentList() {
        return paymentListService.getPaymentList();
    }
}
