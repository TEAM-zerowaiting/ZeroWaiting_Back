package com.zerowaiting.zwapi.reservation.user.reserve;

import com.zerowaiting.zwapi.reservation.shared.domain.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReserveRepository extends JpaRepository<Reservation, Long> {

}
