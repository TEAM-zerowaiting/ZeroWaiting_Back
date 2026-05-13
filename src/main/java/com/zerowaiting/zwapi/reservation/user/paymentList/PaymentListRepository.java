package com.zerowaiting.zwapi.reservation.user.paymentList;

import com.zerowaiting.zwapi.payment.user.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentListRepository extends JpaRepository<Payment, Long> {
    //예약 객체 안에 있는 user의 id를 기준으로 결제 내역을 최신순으로 가져옴.
    List<Payment> findByReservation_User_idOrderByCreatedAtDesc(Long userId);
}
