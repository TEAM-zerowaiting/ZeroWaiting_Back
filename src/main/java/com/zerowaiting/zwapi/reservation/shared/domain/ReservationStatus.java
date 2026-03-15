package com.zerowaiting.zwapi.reservation.shared.domain;

public enum ReservationStatus {
    PAYMENT_APPROVAL,   //예약 승인 전
    APPROVED,           //사장님 수락(예약 확정)
    REJECTED,           //사장님 거절(예약 취소)
    CANCEL_REQUESTED,   //유저의 취소 요청
    PAYMENT_CONFIRMED,  //유저의 결제 확정
    UNAVAILABLE,        //이용 불가
    USING_COMPLETED     //이용 완료
}
