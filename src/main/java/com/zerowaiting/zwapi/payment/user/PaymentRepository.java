package com.zerowaiting.zwapi.payment.user;

import com.zerowaiting.zwapi.reservation.shared.domain.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;


public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Payment findByReservation(Reservation reservation);
}
