package com.zerowaiting.zwapi.reservation.manager;

import com.zerowaiting.zwapi.reservation.shared.domain.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservationMgmtRepository extends JpaRepository<Reservation, Long> {
    //특정 가게 모든 예약 목록 조회 - 예약 시간 최신순
    List<Reservation> findAllByStore_IdOrderByCreatedAtDesc(Long storeId);
}
