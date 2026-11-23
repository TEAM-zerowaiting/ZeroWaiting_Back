package com.zerowaiting.zwapi.reservation.user.paymentList;

import com.zerowaiting.zwapi.payment.user.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentListRepository extends JpaRepository<Payment, Long> {
    //예약 객체 안에 있는 user의 id를 기준으로 결제 내역을 최신순으로 가져옴.
    // 1. findByReservation_User_Id: 특정 유저의 결제 내역을 찾음
    // 2. AndReservation_UserDeleteFalse: 그 중 유저가 삭제하지 않은(false) 내역만 필터링
    // 3. OrderByCreatedAtDesc: 최신순 정렬
    List<Payment> findByReservation_User_IdAndReservation_UserDeleteFalseOrderByCreatedAtDesc(Long userId);
}
