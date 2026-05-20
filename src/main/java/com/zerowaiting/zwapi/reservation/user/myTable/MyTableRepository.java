package com.zerowaiting.zwapi.reservation.user.myTable;

import com.zerowaiting.zwapi.global.enums.ReservationStatus;
import com.zerowaiting.zwapi.reservation.shared.domain.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MyTableRepository extends JpaRepository<Reservation, Long> {
    //특정 유저의 예약 중, 특정상태(IN_USE)인 가장 최근 예약을 가져오는 메소드
    Optional<Reservation> findTopByUserIdAndStatusOrderByDateTimeDesc(Long userId, ReservationStatus status);
}
