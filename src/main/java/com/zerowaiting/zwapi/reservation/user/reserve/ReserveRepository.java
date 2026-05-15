package com.zerowaiting.zwapi.reservation.user.reserve;

import com.zerowaiting.zwapi.reservation.shared.domain.Reservation;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface ReserveRepository extends JpaRepository<Reservation, Long> {
    @Query("select r from Reservation r where r.dateTime >= :now and r.dateTime <= :reservationTime")
    List<Reservation> findByTime(@Param("now") LocalDateTime now, @Param("reservationTime") LocalDateTime reservationTime);
}
