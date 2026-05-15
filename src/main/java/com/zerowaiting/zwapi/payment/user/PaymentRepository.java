package com.zerowaiting.zwapi.payment.user;

import com.zerowaiting.zwapi.reservation.shared.domain.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.lang.ScopedValue;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Payment findByReservation(Reservation reservation);
}
