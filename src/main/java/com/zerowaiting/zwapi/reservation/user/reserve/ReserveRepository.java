package com.zerowaiting.zwapi.reservation.user.reserve;

import com.zerowaiting.zwapi.reservation.shared.domain.Reservation;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReserveRepository extends JpaRepository<Reservation, Long> {
    //예약, 가게, 결제, 예약메뉴, 그리고 예약메뉴 안의 메뉴(Menu)까지 한 번에 가져옵니다.
    @EntityGraph(attributePaths = {"store", "payment","reserveMenus","reserveMenus.menu"})
    Optional<Reservation> findByIdAndUserId(Long id, Long userId);
}
