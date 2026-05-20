package com.zerowaiting.zwapi.reservation.user.reserve;

import com.zerowaiting.zwapi.reservation.shared.domain.Reservation;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

import com.zerowaiting.zwapi.global.enums.ReservationStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.Optional;

public interface ReserveRepository extends JpaRepository<Reservation, Long> {
    @Query("select r from Reservation r where r.dateTime >= :now and r.dateTime <= :reservationTime")
    List<Reservation> findByTime(@Param("now") LocalDateTime now, @Param("reservationTime") LocalDateTime reservationTime);

    //예약, 가게, 결제, 예약메뉴, 그리고 예약메뉴 안의 메뉴(Menu)까지 한 번에 가져옵니다.
    @EntityGraph(attributePaths = {"store", "payment","reserveMenus","reserveMenus.menu"})
    Optional<Reservation> findByIdAndUserId(Long id, Long userId);

    //특정 테이블의 특정 기간(오늘) 내의 유효한 예약 목록을 조회합니다.
    List<Reservation> findByTableIdAndDateTimeBetweenAndStatusIn(
            Long tableId,
            LocalDateTime start,
            LocalDateTime end,
            List<ReservationStatus> statuses
    );
}
