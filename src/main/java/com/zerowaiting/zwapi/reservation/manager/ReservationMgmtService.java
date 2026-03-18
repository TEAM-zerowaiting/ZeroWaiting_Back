package com.zerowaiting.zwapi.reservation.manager;

import com.zerowaiting.zwapi.reservation.manager.dto.ReservationResponse;
import com.zerowaiting.zwapi.reservation.shared.domain.Reservation;
import com.zerowaiting.zwapi.reservation.shared.domain.ReservationStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReservationMgmtService {
    private final ReservationMgmtRepository reservationMgmtRepository;

    public List<ReservationResponse> getReservationsForManager(Long storeId) {
        return reservationMgmtRepository.findAllByStore_IdOrderByCreatedAtDesc(storeId)
                .stream()
                .map(ReservationResponse::fromEntity)
                .collect(Collectors.toList());
    }

    //예약 승인
    @Transactional
    public void approveReservation(Long reservationId) {
        //예약 내역 조회
        Reservation reservation = reservationMgmtRepository.findById(reservationId)
                .orElseThrow(()->new IllegalArgumentException("해당 예약을 찾을 수 없습니다. id=" + reservationId));

        //상태 검증
        if(reservation.getStatus() != ReservationStatus.PAYMENT_APPROVAL){
            throw new IllegalStateException("승인대기(PAYMENT_APPROVAL) 상태의 예약만 승인할 수 있습니다.");
        }

        //상태 변경(더티 체킹으로 인해 트랜잭션 종료시 DB에 자동 반영)
        reservation.updateStatus(ReservationStatus.APPROVED,"사장님이 예약을 승인했습니다.");
    }

    //예약 거절
    @Transactional
    public void rejectReservation(Long reservationId, String reason) {
        Reservation reservation = reservationMgmtRepository.findById(reservationId)
                .orElseThrow(()->new IllegalArgumentException("해당 예약을 찾을 수 없습니다. id=" + reservationId));

        //이미 승인됐거나 취소된 예약은 거절할 수 없도록 방어 로직
        if(reservation.getStatus() != ReservationStatus.PAYMENT_APPROVAL){
            throw new IllegalStateException("승인 대기(PAYMENT_APPROVAL) 상태의 예약만 거절할 수 있습니다.");
        }

        //상태 변경, 입력받은 거절 사유 넣음
        reservation.updateStatus(ReservationStatus.REJECTED,reason);
    }
}
